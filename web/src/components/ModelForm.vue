<script setup>
// Creation d'un modele par le lien createModel de la racine (POST) ; les erreurs de validation
// renvoyees par l'API (BODY_NOT_VALID) sont affichees dans la langue choisie.
import { onMounted, reactive, ref } from 'vue';
import { call, follow, withParams } from '../api.js';
import { t } from '../i18n.js';

const props = defineProps({ root: Object });
const emit = defineEmits(['cancel', 'created']);
const users = ref([]);
const errors = ref([]);
const form = reactive({ name: '', description: '', framework: 'pytorch', version: '1.0.0', tags: '', owner: '' });

onMounted(async () => {
  users.value = (await call(withParams(props.root._links.users.href, { limit: 50, sort: 'lastName' }))).data;
  form.owner = users.value[0]?.id ?? '';
});

async function submit() {
  errors.value = [];
  try {
    const created = await follow(props.root._links.createModel, {
      body: { ...form, tags: form.tags.split(',').map((s) => s.trim()).filter(Boolean) },
    });
    emit('created', created._links.self);
  } catch (e) {
    const d = e.payload?.detail;
    errors.value = Array.isArray(d) ? d.map((x) => `${x.field} : ${x.msg}`) : [d ?? e.message];
  }
}
</script>

<template>
  <form class="form" @submit.prevent="submit">
    <h2>{{ root._links.createModel.title }}</h2>
    <label>{{ t('name') }} <input v-model="form.name" /></label>
    <label>{{ t('description') }} <textarea v-model="form.description" rows="3"></textarea></label>
    <div class="row">
      <label>{{ t('framework') }}
        <select v-model="form.framework"><option v-for="fw in ['pytorch', 'tensorflow', 'sklearn', 'xgboost', 'other', 'keras']" :key="fw">{{ fw }}</option></select>
      </label>
      <label>{{ t('version') }} <input v-model="form.version" /></label>
    </div>
    <label>{{ t('tags') }} <input v-model="form.tags" placeholder="nlp, classification" /></label>
    <label>{{ t('owner') }}
      <select v-model="form.owner"><option v-for="u in users" :key="u.id" :value="u.id">{{ u.firstName }} {{ u.lastName }}</option></select>
    </label>
    <ul v-if="errors.length" class="error"><li v-for="err in errors" :key="err">{{ err }}</li></ul>
    <div class="row">
      <button class="primary">{{ t('create') }}</button>
      <button type="button" class="ghost" @click="emit('cancel')">{{ t('cancel') }}</button>
    </div>
  </form>
</template>
