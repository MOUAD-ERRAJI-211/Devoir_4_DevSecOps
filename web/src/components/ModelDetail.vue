<script setup>
// Detail d'un modele : proprietaire et evaluations obtenus en suivant les liens owner et evaluations,
// suppression par le lien delete (verbe DELETE fourni par l'API), ajout d'une evaluation par addEvaluation.
import { onMounted, reactive, ref } from 'vue';
import { call, follow, withParams } from '../api.js';
import { t } from '../i18n.js';

const props = defineProps({ self: Object, root: Object });
const emit = defineEmits(['back', 'deleted', 'notify']);

const model = ref(null);
const owner = ref(null);
const evaluations = ref([]);
const users = ref([]);
const errors = ref([]);
const form = reactive({ metric: 'accuracy', value: 0.9, datasetName: '', comment: '', author: '' });

async function load() {
  model.value = await follow(props.self);
  [owner.value, evaluations.value] = await Promise.all([
    follow(model.value._links.owner),
    follow(model.value._links.evaluations).then((p) => p.data),
  ]);
}

async function remove() {
  if (!confirm(t('confirmDelete'))) return;
  await follow(model.value._links.delete);
  emit('deleted');
}

async function addEvaluation() {
  errors.value = [];
  try {
    await follow(model.value._links.addEvaluation, { body: { ...form, model: model.value.id } });
    emit('notify', t('evalAdded'));
    form.datasetName = ''; form.comment = '';
    evaluations.value = (await follow(model.value._links.evaluations)).data;
  } catch (e) {
    const d = e.payload?.detail;
    errors.value = Array.isArray(d) ? d.map((x) => `${x.field} : ${x.msg}`) : [d ?? e.message];
  }
}

onMounted(async () => {
  await load();
  users.value = (await call(withParams(props.root._links.users.href, { limit: 50, sort: 'lastName' }))).data;
  form.author = users.value[0]?.id ?? '';
});
</script>

<template>
  <button class="ghost" @click="emit('back')">{{ t('back') }}</button>
  <article v-if="model" class="detail">
    <div class="card-head">
      <h2>{{ model.name }}</h2>
      <span class="badge" :data-fw="model.framework">{{ model.framework }} · v{{ model.version }}</span>
    </div>
    <p>{{ model.description }}</p>
    <div class="tags"><span v-for="tag in model.tags" :key="tag" class="tag">#{{ tag }}</span></div>
    <p class="muted small">⬇ {{ model.downloads.toLocaleString() }} {{ t('downloads') }} · {{ t('published') }} {{ model.publishDate }}</p>

    <h3>{{ t('owner') }}</h3>
    <p v-if="owner">{{ owner.title }} {{ owner.firstName }} {{ owner.lastName }} — {{ owner.organization }} — {{ owner.email }}</p>

    <h3>{{ t('evaluations') }} ({{ evaluations.length }})</h3>
    <p v-if="!evaluations.length" class="muted">{{ t('noEval') }}</p>
    <table v-else>
      <thead><tr><th>{{ t('metric') }}</th><th>{{ t('value') }}</th><th>{{ t('dataset') }}</th><th>{{ t('author') }}</th><th>{{ t('published') }}</th></tr></thead>
      <tbody>
        <tr v-for="e in evaluations" :key="e.id">
          <td>{{ e.metric }}</td><td><strong>{{ e.value }}</strong></td><td>{{ e.datasetName }}</td>
          <td>{{ e.author.firstName }} {{ e.author.lastName }}</td><td class="small">{{ e.publishDate }}</td>
        </tr>
      </tbody>
    </table>

    <form class="inline-form" @submit.prevent="addEvaluation">
      <h3>{{ model._links.addEvaluation.title }}</h3>
      <select v-model="form.metric"><option v-for="m in ['accuracy', 'f1', 'auc', 'rmse', 'mae']" :key="m">{{ m }}</option></select>
      <input v-model.number="form.value" type="number" step="any" :placeholder="t('value')" />
      <input v-model="form.datasetName" :placeholder="t('dataset')" />
      <input v-model="form.comment" :placeholder="t('comment')" />
      <select v-model="form.author"><option v-for="u in users" :key="u.id" :value="u.id">{{ u.firstName }} {{ u.lastName }}</option></select>
      <button class="primary">{{ t('save') }}</button>
      <ul v-if="errors.length" class="error"><li v-for="err in errors" :key="err">{{ err }}</li></ul>
    </form>

    <h3>{{ t('links') }}</h3>
    <ul class="links">
      <li v-for="(l, rel) in model._links" :key="rel"><code>{{ rel }}</code> <span class="method">{{ l.method ?? 'GET' }}</span> {{ l.href }} <em v-if="l.title">— {{ l.title }}</em></li>
    </ul>
    <button class="danger" @click="remove">{{ model._links.delete.title }}</button>
  </article>
</template>
