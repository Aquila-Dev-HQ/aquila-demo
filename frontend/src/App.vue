<template>
  <header class="site-header">
    <RouterLink to="/" class="site-title">Example Site</RouterLink>
    <!-- A plain link: the admin is a separate app served by the server, not a route of this one. -->
    <a href="/cms/admin/">Admin →</a>
  </header>
  <main>
    <RouterView />
  </main>
</template>
