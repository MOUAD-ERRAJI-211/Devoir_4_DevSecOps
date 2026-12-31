<script setup>
// Panneau "Reseau" : la derniere requete et les en-tetes de reponse lisibles grace au CORS
// (Access-Control-Expose-Headers) : version, langue, cache, pagination.
import { state } from '../api.js';
import { t } from '../i18n.js';
</script>

<template>
  <aside class="network">
    <h3>{{ t('network') }}</h3>
    <template v-if="state.last">
      <p><span class="method">{{ state.last.method }}</span> <span :class="state.last.status < 400 ? 'ok' : 'ko'">{{ state.last.status }}</span> · {{ state.last.ms }} ms</p>
      <p class="url">{{ state.last.href }}</p>
      <dl>
        <template v-for="(v, k) in state.last.headers" :key="k"><dt>{{ k }}</dt><dd>{{ v }}</dd></template>
      </dl>
    </template>
  </aside>
</template>
