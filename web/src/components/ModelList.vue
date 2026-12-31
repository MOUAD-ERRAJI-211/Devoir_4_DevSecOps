<script setup>
// Liste des modeles : recherche, filtre, tri, taille de page ; la pagination suit _links.next / _links.prev.
import { onMounted, reactive, ref } from 'vue';
import { call, follow, withParams } from '../api.js';
import { t } from '../i18n.js';

const props = defineProps({ root: Object });
const emit = defineEmits(['open']);

const page = ref(null);
const error = ref('');
const f = reactive({ q: '', framework: '', sort: '-publishDate', limit: 5 });

async function load(href) {
  error.value = '';
  try {
    page.value = await call(href ?? withParams(props.root._links.models.href, { ...f, page: 0 }));
  } catch (e) {
    error.value = e.payload?.detail ?? e.message;
  }
}

async function exportCsv() {
  const { text } = await call(withParams(props.root._links.models.href, { ...f, limit: 50 }), { accept: 'text/csv' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(new Blob([text], { type: 'text/csv' }));
  a.download = 'modeles.csv';
  a.click();
}

let timer;
function debounced() { clearTimeout(timer); timer = setTimeout(() => load(), 300); }
onMounted(() => load());
</script>

<template>
  <div class="filters">
    <input v-model="f.q" type="search" :placeholder="t('search')" @input="debounced" />
    <label>{{ t('framework') }}
      <select v-model="f.framework" @change="load()">
        <option value="">{{ t('all') }}</option>
        <option v-for="fw in ['pytorch', 'tensorflow', 'sklearn', 'xgboost', 'other']" :key="fw">{{ fw }}</option>
      </select>
    </label>
    <label>{{ t('sort') }}
      <select v-model="f.sort" @change="load()">
        <option value="-publishDate">{{ t('sortNew') }}</option>
        <option value="-downloads">{{ t('sortDownloads') }}</option>
        <option value="name">{{ t('sortName') }}</option>
      </select>
    </label>
    <label>{{ t('perPage') }}
      <select v-model.number="f.limit" @change="load()"><option>5</option><option>10</option><option>20</option></select>
    </label>
    <button class="ghost" @click="exportCsv">{{ t('csv') }}</button>
  </div>

  <p v-if="error" class="error">{{ error }}</p>

  <template v-if="page">
    <p class="muted">{{ page.meta.total }} {{ t('models') }} — {{ t('page') }} {{ page.meta.page + 1 }} {{ t('of') }} {{ Math.max(1, page.meta.totalPages) }}</p>
    <ul class="cards">
      <li v-for="m in page.data" :key="m.id" class="card" @click="emit('open', m._links.self)">
        <div class="card-head">
          <strong>{{ m.name }}</strong>
          <span class="badge" :data-fw="m.framework">{{ m.framework }} · v{{ m.version }}</span>
        </div>
        <p>{{ m.description }}</p>
        <div class="tags"><span v-for="tag in m.tags" :key="tag" class="tag">#{{ tag }}</span></div>
        <p class="muted small">⬇ {{ m.downloads.toLocaleString() }} {{ t('downloads') }} · {{ t('published') }} {{ m.publishDate }} · {{ m.owner.firstName }} {{ m.owner.lastName }}</p>
      </li>
    </ul>
    <nav class="pager">
      <button :disabled="!page._links.prev" @click="load(page._links.prev.href)">{{ t('prev') }}</button>
      <button :disabled="!page._links.next" @click="load(page._links.next.href)">{{ t('next') }}</button>
    </nav>
  </template>
</template>
