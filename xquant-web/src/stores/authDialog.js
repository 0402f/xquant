import { reactive } from 'vue'

export const authDialogState = reactive({
  visible: false,
  mode: 'login',
  redirect: ''
})

export function openAuthDialog(mode = 'login', redirect = '') {
  authDialogState.mode = mode === 'register' ? 'register' : 'login'
  authDialogState.redirect = redirect
  authDialogState.visible = true
}
