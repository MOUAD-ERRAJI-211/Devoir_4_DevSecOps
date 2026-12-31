<script setup>
// Application web du bonus (Devoir 3) : elle part de la racine /v2/ et suit les liens hypermedia.
import { onMounted, ref, watch } from 'vue';
import { API_ROOT, call, follow, state } from './api.js';
import { t } from './i18n.js';
import ModelList from './components/ModelList.vue';
import ModelDetail from './components/ModelDetail.vue';
import ModelForm from './components/ModelForm.vue';
import NetworkPanel from './components/NetworkPanel.vue';

const root = ref(null);         // reponse de GET /v2/ : liens vers les collections
const view = ref('list');       // list | detail | new
const selected = ref(null);     // lien "self" du modele ouvert
const flash = ref('');
const listKey = ref(0);

async function loadRoot() {
  root.value = await call(`${API_ROOT}/v2/`);
}

function open(link) { selected.value = link; view.value = 'detail'; }
function notify(message) { flash.value = message; setTimeout(() => (flash.value = ''), 3000); }
function backToList(message) { if (message) notify(message); view.value = 'list'; listKey.value++; }

// changer de langue recharge la vue : messages, titres de liens et dates arrivent traduits par l'API
watch(() => state.lang, () => { loadRoot(); listKey.value++; });
onMounted(loadRoot);
</script>

<template>
  <header class="top">
    <div>
      <h1>{{ t('title') }}</h1>
      <p class="muted">{{ t('subtitle') }} — <code>{{ API_ROOT }}/v2/</code></p>
    </div>
    <div class="actions">
      <button v-if="view === 'list' && root" class="primary" @click="view = 'new'">+ {{ t('newModel') }}</button>
      <div class="lang" role="group" aria-label="langue">
        <button :class="{ on: state.lang === 'fr' }" @click="state.lang = 'fr'">FR</button>
        <button :class="{ on: state.lang === 'en' }" @click="state.lang = 'en'">EN</button>
      </div>
    </div>
  </header>

  <p v-if="flash" class="flash">{{ flash }}</p>

  <main v-if="root" class="layout">
    <section class="content">
      <ModelList v-if="view === 'list'" :key="listKey" :root="root" @open="open" />
      <ModelDetail v-else-if="view === 'detail'" :self="selected" :root="root"
                   @back="backToList()" @deleted="backToList(t('deleted'))" @notify="notify" />
      <ModelForm v-else :root="root" @cancel="view = 'list'" @created="(link) => { notify(t('created')); open(link); }" />
    </section>
    <NetworkPanel />
  </main>
</template>
