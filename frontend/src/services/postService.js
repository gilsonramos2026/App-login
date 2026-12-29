import { apiFetch } from './api';

export const postService = {
  getAll: () => apiFetch('/posts'),

  create: (postData) =>
    apiFetch('/posts', {
      method: 'POST',
      body: JSON.stringify(postData),
    }),

  delete: (id) =>
    apiFetch(`/posts/${id}`, {
      method: 'DELETE',
    }),
};
