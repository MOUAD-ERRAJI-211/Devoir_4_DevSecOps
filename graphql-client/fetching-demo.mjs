// Devoir 3 (bonus) : exemple concret de sur-recuperation (over-fetching) et de
// sous-recuperation (under-fetching) avec l'API REST, puis la meme chose en GraphQL.
//   npm run fetching        (API sur http://localhost:8080)
const API = process.env.API ?? 'http://localhost:8080';

let requests = 0;
let bytes = 0;
async function get(path) {
  const res = await fetch(API + path, { headers: { Accept: 'application/json' } });
  const text = await res.text();
  requests += 1;
  bytes += Buffer.byteLength(text);
  console.log(`  GET ${path.padEnd(58)} ${String(Buffer.byteLength(text)).padStart(6)} octets`);
  return JSON.parse(text);
}
async function graphql(query) {
  const body = JSON.stringify({ query });
  const res = await fetch(`${API}/graphql`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body });
  const text = await res.text();
  requests += 1;
  bytes += Buffer.byteLength(text);
  console.log(`  POST /graphql ${' '.repeat(50)} ${String(Buffer.byteLength(text)).padStart(6)} octets`);
  return JSON.parse(text).data;
}
function reset() { requests = 0; bytes = 0; }
function total(label) { console.log(`  => ${label} : ${requests} requete(s), ${bytes} octets\n`); return { requests, bytes }; }

async function main() {
  // ---------------------------------------------------------------- sur-recuperation
  console.log('\n1) SUR-RECUPERATION : afficher seulement le nom et le nombre de telechargements des modeles');
  console.log('REST : GET /models renvoie tous les champs de chaque modele (description, tags, dates, proprietaire...)');
  reset();
  const page = await get('/models?limit=50');
  const fields = Object.keys(page.data[0]).length + Object.keys(page.data[0].owner).length - 1;
  console.log(`  champs recus par modele : ${fields}, champs utiles : 2 (name, downloads)`);
  const restOver = total('REST');

  console.log('GraphQL : le client demande exactement les deux champs');
  reset();
  await graphql('{ models(limit: 50) { data { name downloads } } }');
  const gqlOver = total('GraphQL');
  console.log(`  GraphQL transfere ${Math.round(100 - (gqlOver.bytes * 100) / restOver.bytes)} % d'octets en moins.`);

  // ---------------------------------------------------------------- sous-recuperation
  console.log('\n2) SOUS-RECUPERATION : page detail d\'un modele avec l\'email et l\'organisation de son proprietaire,');
  console.log('   ses evaluations et l\'organisation de chaque evaluateur');
  const target = page.data.find((m) => m.name === 'yolov8-traffic') ?? page.data[0];
  console.log(`REST : une requete ne suffit pas (le modele ne contient qu'un apercu du proprietaire et aucune evaluation)`);
  reset();
  const model = await get(`/models/${target.id}`);
  await get(`/users/${model.owner.id}`);                       // email, organisation du proprietaire
  const evals = await get(`/models/${target.id}/evaluations`);  // evaluations
  for (const authorId of new Set(evals.data.map((e) => e.author.id))) {
    await get(`/users/${authorId}`);                            // organisation de chaque evaluateur (N requetes)
  }
  const restUnder = total('REST');

  console.log('GraphQL : une seule requete parcourt les relations');
  reset();
  const data = await graphql(`{ model(id: "${target.id}") {
      name framework version
      owner { email organization }
      evaluations { metric value author { firstName lastName organization } } } }`);
  console.log('  ' + JSON.stringify(data.model));
  const gqlUnder = total('GraphQL');
  console.log(`  ${restUnder.requests} allers-retours REST contre ${gqlUnder.requests} en GraphQL.`);
}

main().catch((e) => { console.error(e); process.exit(1); });
