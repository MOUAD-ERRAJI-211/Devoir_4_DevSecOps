// Acces a l'API REST v2 du registre (Devoir 3).
// Le client ne construit qu'une seule URL, la racine /v2/ : toutes les autres adresses viennent des
// liens hypermedia (_links) des reponses (HATEOAS, niveau 3 de Richardson).
import { reactive } from 'vue';

export const API_ROOT = import.meta.env.VITE_API ?? 'http://localhost:8080';

/** Etat partage : langue choisie et derniere reponse (en-tetes affiches dans le panneau "Reseau"). */
export const state = reactive({ lang: 'fr', last: null });

// Cache HTTP : l'API renvoie Cache-Control: max-age=60 sur les GET, le navigateur garde donc les reponses
// une minute. Apres une ecriture (POST, PATCH, DELETE) on demande au navigateur de revalider pendant
// cette minute (cache: 'no-cache') : il renvoie l'ETag dans If-None-Match, l'API repond 304 si rien
// n'a change ou 200 avec la nouvelle version.
let revalidateUntil = 0;

/** Appel HTTP : la langue part dans Accept-Language, la reponse est decrite pour le panneau "Reseau". */
export async function call(href, { method = 'GET', body, accept = 'application/json' } = {}) {
  const started = performance.now();
  const res = await fetch(href, {
    method,
    cache: method === 'GET' && Date.now() < revalidateUntil ? 'no-cache' : 'default',
    headers: {
      Accept: accept,
      'Accept-Language': state.lang,
      ...(body ? { 'Content-Type': 'application/json' } : {}),
    },
    body: body ? JSON.stringify(body) : undefined,
  });
  const headers = {};
  // seuls les en-tetes "exposes" par le CORS de l'API sont lisibles ici
  for (const h of ['content-type', 'content-language', 'api-version', 'etag', 'last-modified',
                   'cache-control', 'x-total-count', 'link', 'location']) {
    const v = res.headers.get(h);
    if (v) headers[h] = v;
  }
  if (method !== 'GET') revalidateUntil = Date.now() + 60_000;
  state.last = { method, href, status: res.status, ms: Math.round(performance.now() - started), headers };
  if (accept !== 'application/json') return { res, text: await res.text() };
  const data = res.status === 204 ? null : await res.json();
  if (!res.ok) {
    const err = new Error(data?.message ?? res.statusText);
    err.payload = data;
    throw err;
  }
  return data;
}

/** Suit un lien hypermedia : {href, method}. */
export function follow(link, options = {}) {
  return call(link.href, { method: link.method ?? 'GET', ...options });
}

/** Ajoute des parametres de requete a un lien (filtres, tri, taille de page). */
export function withParams(href, params) {
  const url = new URL(href);
  for (const [k, v] of Object.entries(params)) {
    if (v === '' || v === null || v === undefined) url.searchParams.delete(k);
    else url.searchParams.set(k, v);
  }
  return url.toString();
}
