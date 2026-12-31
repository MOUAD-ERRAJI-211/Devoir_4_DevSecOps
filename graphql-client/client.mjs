// Devoir 3 (bonus) : client GraphQL du registre de modeles ML.
// Montre les trois types d'operations : requete (query), mutation et abonnement (subscription).
//   npm install && npm run demo          (API sur http://localhost:8080)
//   API=http://localhost:8090 npm run demo   (API deployee par le pipeline)
import { createClient } from 'graphql-ws';
import WebSocket from 'ws';

const API = process.env.API ?? 'http://localhost:8080';
const WS = API.replace(/^http/, 'ws') + '/graphql';

const line = (title) => console.log(`\n=== ${title} ${'='.repeat(Math.max(0, 70 - title.length))}`);
const show = (value) => console.log(JSON.stringify(value, null, 2));

/** Requete ou mutation : un POST JSON sur /graphql. */
async function graphql(query, variables = {}) {
  const res = await fetch(`${API}/graphql`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
    body: JSON.stringify({ query, variables }),
  });
  const body = await res.json();
  if (body.errors) {
    console.log('Erreurs GraphQL :');
    show(body.errors.map((e) => ({ message: e.message, code: e.extensions?.code })));
  }
  return body.data;
}

const wait = (ms) => new Promise((r) => setTimeout(r, ms));

async function main() {
  console.log(`Client GraphQL -> ${API}/graphql (abonnements : ${WS})`);

  // ------------------------------------------------------------------ 1. requete
  line('1. Requete : modeles pytorch, avec proprietaire et evaluations');
  const q = await graphql(`
    query TopPytorch($filter: ModelFilter, $limit: Int) {
      models(filter: $filter, sort: "-downloads", limit: $limit) {
        total
        data {
          name
          downloads
          owner { firstName lastName organization }
          evaluations { metric value author { lastName } }
          bestAccuracy: bestScore(metric: "accuracy")
        }
      }
    }`, { filter: { framework: 'pytorch' }, limit: 5 });
  show(q);

  // ------------------------------------------------------------------ 2. abonnements
  line('2. Abonnements : modelPublished et evaluationAdded (WebSocket)');
  const ws = createClient({ url: WS, webSocketImpl: WebSocket });
  const received = [];
  const stopModels = ws.subscribe(
    { query: 'subscription { modelPublished { id name framework owner { lastName } } }' },
    { next: (msg) => { received.push(msg.data); console.log('  <- evenement modelPublished :', JSON.stringify(msg.data.modelPublished)); },
      error: (e) => console.error('  erreur abonnement', e), complete: () => {} });
  const stopEvals = ws.subscribe(
    { query: 'subscription { evaluationAdded { metric value model { name } author { firstName } } }' },
    { next: (msg) => { received.push(msg.data); console.log('  <- evenement evaluationAdded :', JSON.stringify(msg.data.evaluationAdded)); },
      error: (e) => console.error('  erreur abonnement', e), complete: () => {} });
  await wait(1500); // le temps que les abonnements soient enregistres

  // ------------------------------------------------------------------ 3. mutations
  line('3. Mutations : createUser, createModel, createEvaluation, updateModel');
  const stamp = Date.now().toString(36);
  const { createUser: user } = await graphql(`
    mutation($input: UserInput!) { createUser(input: $input) { id firstName lastName email } }`,
    { input: { title: 'mr', firstName: 'Client', lastName: 'GraphQL', email: `graphql.${stamp}@example.com`, organization: 'INPT' } });
  console.log('  createUser ->', JSON.stringify(user));

  const { createModel: model } = await graphql(`
    mutation($input: ModelInput!) { createModel(input: $input) { id name framework tags owner { email } } }`,
    { input: { name: `gql-demo-${stamp}`, description: 'Modele cree par le client GraphQL', framework: 'sklearn',
               version: '1.0.0', tags: ['demo', 'GraphQL'], owner: user.id } });
  console.log('  createModel ->', JSON.stringify(model));

  // un modele publie par l'API REST declenche aussi l'abonnement GraphQL
  const rest = await fetch(`${API}/models`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name: `rest-demo-${stamp}`, framework: 'pytorch', version: '0.1.0', owner: user.id }),
  });
  console.log(`  POST /models (API REST) -> ${rest.status}`);

  const { createEvaluation: evaluation } = await graphql(`
    mutation($input: EvaluationInput!) { createEvaluation(input: $input) { id metric value } }`,
    { input: { metric: 'accuracy', value: 0.91, datasetName: 'Demo-set', comment: 'Evaluation creee par GraphQL',
               author: user.id, model: model.id } });
  console.log('  createEvaluation ->', JSON.stringify(evaluation));

  const { updateModel: updated } = await graphql(`
    mutation($id: ID!) { updateModel(id: $id, input: { downloads: 42, version: "1.1.0" }) { name version downloads } }`,
    { id: model.id });
  console.log('  updateModel ->', JSON.stringify(updated));

  line('4. Erreur de validation (memes regles que l API REST)');
  await graphql(`mutation { createModel(input: { name: "x", framework: "keras", version: "1", owner: "${user.id}" }) { id } }`);

  await wait(1500);
  stopModels();
  stopEvals();
  await ws.dispose();
  console.log(`\n${received.length} evenements recus par abonnement.`);

  // ------------------------------------------------------------------ nettoyage
  line('5. Nettoyage : deleteUser (supprime aussi ses modeles et evaluations)');
  const { deleteUser } = await graphql('mutation($id: ID!) { deleteUser(id: $id) }', { id: user.id });
  console.log('  deleteUser ->', deleteUser);
}

main().catch((e) => { console.error(e); process.exit(1); });
