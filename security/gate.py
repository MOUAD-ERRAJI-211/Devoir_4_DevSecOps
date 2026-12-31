#!/usr/bin/env python3
"""Seuil bloquant du pipeline (Devoir 4, partie 4b).

Lit les rapports des scanners, donne a chaque resultat un score CVSS (reel ou equivalent),
retire les risques acceptes (security/risk-acceptance.yml) et echoue si un resultat
depasse le seuil (par defaut CVSS > 5.0).

Usage : python3 security/gate.py --threshold 5.0 --reports reports/ --summary gate-summary.json

Scores utilises
  * Trivy (SCA, image) : score CVSS v3 fourni par la base (NVD, GHSA ou distribution), le plus eleve.
  * Outils sans CVSS : niveau de severite converti en score equivalent (table SEVERITY_SCORE) :
      CRITICAL 9.0 | HIGH 7.5 | MEDIUM 5.0 | LOW 2.0 | INFO 0.0
    MEDIUM vaut 5.0, exactement le seuil : il est signale mais ne bloque pas (> 5 strict).
  * Semgrep : ERROR -> HIGH, WARNING -> MEDIUM, INFO -> LOW.
  * OWASP ZAP : riskcode 3 -> HIGH, 2 -> MEDIUM, 1 -> LOW, 0 -> INFO.
  * Gitleaks : tout secret detecte -> CRITICAL (un secret publie est compromis).
"""
import argparse
import datetime as dt
import json
import os
import sys
from pathlib import Path

SEVERITY_SCORE = {"CRITICAL": 9.0, "HIGH": 7.5, "MEDIUM": 5.0, "LOW": 2.0, "INFO": 0.0, "UNKNOWN": 5.0}
SEMGREP_SEVERITY = {"ERROR": "HIGH", "WARNING": "MEDIUM", "INFO": "LOW"}
ZAP_RISK = {"3": "HIGH", "2": "MEDIUM", "1": "LOW", "0": "INFO"}


def finding(tool, fid, title, severity, score, location, score_source):
    return {"tool": tool, "id": fid, "title": title, "severity": severity, "score": round(float(score), 1),
            "location": location, "score_source": score_source}


def trivy_cvss(v):
    best = None
    for src in (v.get("CVSS") or {}).values():
        s = src.get("V3Score") or src.get("V40Score")
        if s is not None and (best is None or s > best):
            best = s
    return best


def parse_trivy(path, tool):
    data = json.loads(path.read_text(encoding="utf-8"))
    out = []
    for res in data.get("Results") or []:
        target = res.get("Target", "")
        for v in res.get("Vulnerabilities") or []:
            sev = v.get("Severity", "UNKNOWN")
            score = trivy_cvss(v)
            src = "CVSS v3"
            if score is None:
                score, src = SEVERITY_SCORE.get(sev, 5.0), "severite"
            out.append(finding(tool, v["VulnerabilityID"],
                               f'{v.get("PkgName")} {v.get("InstalledVersion")} -> {v.get("FixedVersion") or "pas de correctif"}',
                               sev, score, target, src))
        for m in res.get("Misconfigurations") or []:
            if m.get("Status") == "PASS":
                continue
            sev = m.get("Severity", "UNKNOWN")
            out.append(finding(tool, m.get("ID") or m.get("AVDID"), m.get("Title", ""), sev,
                               SEVERITY_SCORE.get(sev, 5.0), target, "severite"))
    return out


def parse_semgrep(path):
    data = json.loads(path.read_text(encoding="utf-8"))
    out = []
    for r in data.get("results", []):
        sev = SEMGREP_SEVERITY.get(r["extra"].get("severity", "INFO"), "LOW")
        loc = f'{r["path"]}:{r["start"]["line"]}'
        out.append(finding("semgrep", r["check_id"].split(".")[-1], r["extra"].get("message", "")[:140],
                           sev, SEVERITY_SCORE[sev], loc, "severite"))
    return out


def parse_zap(path):
    data = json.loads(path.read_text(encoding="utf-8"))
    out = []
    for site in data.get("site", []):
        for a in site.get("alerts", []):
            sev = ZAP_RISK.get(str(a.get("riskcode")), "INFO")
            out.append(finding("zap", f'zap-{a.get("pluginid")}', a.get("alert") or a.get("name", ""), sev,
                               SEVERITY_SCORE[sev], f'{a.get("count", "?")} URL(s)', "severite"))
    return out


def parse_gitleaks(path):
    data = json.loads(path.read_text(encoding="utf-8") or "[]")
    return [finding("gitleaks", l.get("RuleID"), f'secret dans {l.get("File")} (commit {str(l.get("Commit"))[:7]})',
                    "CRITICAL", 9.0, f'{l.get("File")}:{l.get("StartLine")}', "severite") for l in data or []]


PARSERS = {
    "trivy-sbom.json": lambda p: parse_trivy(p, "trivy-sca-java"),
    "trivy-fs.json": lambda p: parse_trivy(p, "trivy-sca-npm"),
    "trivy-image.json": lambda p: parse_trivy(p, "trivy-image"),
    "trivy-config.json": lambda p: parse_trivy(p, "trivy-config"),
    "semgrep.json": parse_semgrep,
    "zap.json": parse_zap,
    "gitleaks.json": parse_gitleaks,
}


def load_acceptances(path):
    """Format tres simple (sans dependance PyYAML) : blocs '- id: ...' avec cles tool, reason, owner, expires."""
    items, cur = [], None
    if not path.exists():
        return items
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.split("#", 1)[0].rstrip()
        if not line.strip():
            continue
        s = line.strip()
        if s.startswith("- "):
            cur = {}
            items.append(cur)
            s = s[2:]
        if cur is not None and ":" in s:
            k, v = s.split(":", 1)
            cur[k.strip()] = v.strip().strip('"').strip("'")
    return items


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--threshold", type=float, default=float(os.environ.get("CVSS_THRESHOLD", 5.0)))
    ap.add_argument("--reports", default="reports")
    ap.add_argument("--acceptances", default="security/risk-acceptance.yml")
    ap.add_argument("--summary", default="gate-summary.json")
    ap.add_argument("--stage", default="static")
    args = ap.parse_args()

    today = dt.date.today()
    accepted = load_acceptances(Path(args.acceptances))
    findings, scanned = [], []
    for f in sorted(Path(args.reports).rglob("*.json")):
        parser = PARSERS.get(f.name)
        if parser:
            scanned.append(f.name)
            findings.extend(parser(f))

    blocking, accepted_hits, warnings = [], [], []
    for x in findings:
        acc = next((a for a in accepted if a.get("id") == x["id"] and a.get("tool", x["tool"]) == x["tool"]), None)
        if acc:
            exp = dt.date.fromisoformat(acc.get("expires", "1970-01-01"))
            if exp >= today:
                accepted_hits.append({**x, "reason": acc.get("reason", ""), "expires": acc.get("expires")})
                continue
            x["title"] += f' (acceptation expiree le {acc.get("expires")})'
        if x["score"] > args.threshold:
            blocking.append(x)
        elif x["score"] >= 4.0:
            warnings.append(x)

    by_tool = {}
    for x in findings:
        t = by_tool.setdefault(x["tool"], {"total": 0, "blocking": 0})
        t["total"] += 1
    for x in blocking:
        by_tool[x["tool"]]["blocking"] += 1

    summary = {"stage": args.stage, "threshold": args.threshold, "reports": scanned, "total": len(findings),
               "blocking": blocking, "accepted": accepted_hits, "warnings": len(warnings), "by_tool": by_tool,
               "passed": not blocking}
    Path(args.summary).write_text(json.dumps(summary, indent=2, ensure_ascii=False), encoding="utf-8")

    md = [f"## Seuil de securite ({args.stage}) : CVSS > {args.threshold} bloque",
          f"Rapports lus : {', '.join(scanned) or 'aucun'}", "",
          "| Outil | Resultats | Bloquants |", "|---|---:|---:|"]
    md += [f"| {t} | {v['total']} | {v['blocking']} |" for t, v in sorted(by_tool.items())]
    if blocking:
        md += ["", f"### {len(blocking)} resultat(s) bloquant(s)", "| Outil | Id | Severite | Score | Detail |",
               "|---|---|---|---:|---|"]
        md += [f"| {b['tool']} | {b['id']} | {b['severity']} | {b['score']} ({b['score_source']}) | {b['title']} |"
               for b in sorted(blocking, key=lambda b: -b["score"])[:40]]
    if accepted_hits:
        md += ["", f"### {len(accepted_hits)} risque(s) accepte(s) (security/risk-acceptance.yml)"]
        md += [f"- `{a['id']}` ({a['tool']}, score {a['score']}) jusqu'au {a['expires']} : {a['reason']}" for a in accepted_hits]
    md += ["", f"Signales sans blocage (4.0 <= score <= {args.threshold}) : {len(warnings)}",
           "", "**Resultat : " + ("REUSSI" if not blocking else "ECHEC, le pipeline est arrete") + "**"]
    text = "\n".join(md)
    print(text)
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as fh:
            fh.write(text + "\n")
    sys.exit(1 if blocking else 0)


if __name__ == "__main__":
    main()
