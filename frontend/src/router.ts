import { createRouter, createWebHistory } from 'vue-router'
import PostList from './views/PostList.vue'
import PostPage from './views/PostPage.vue'

// History mode: real paths, no #. On reload the server must serve index.html for /posts/:slug (see SitePageController).
export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'posts', component: PostList },
    { path: '/posts/:slug', name: 'post', component: PostPage },
  ],
})
