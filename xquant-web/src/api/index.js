import request from './request'

// ---------- 认证 ----------
export const loginApi = (data) => request.post('/auth/login', data)
export const registerApi = (data) => request.post('/auth/register', data)
export const meApi = () => request.get('/auth/me')

// ---------- 个人中心 ----------
export const updateProfileApi = (data) => request.put('/users/me', data)
export const updatePasswordApi = (data) => request.put('/users/me/password', data)

// ---------- 博客前台 ----------
export const getArticlesApi = (params) => request.get('/articles', { params })
export const getArticleDetailApi = (id) => request.get(`/articles/${id}`)
export const getCategoriesApi = () => request.get('/categories')
export const getTagsApi = () => request.get('/tags')
export const getCommentsApi = (articleId) => request.get(`/articles/${articleId}/comments`)
export const addCommentApi = (articleId, data) => request.post(`/articles/${articleId}/comments`, data)

// ---------- 说说 ----------
export const getMomentsApi = (params) => request.get('/moments', { params })
export const adminCreateMomentApi = (data) => request.post('/admin/moments', data)
export const adminUpdateMomentApi = (id, data) => request.put(`/admin/moments/${id}`, data)
export const adminDeleteMomentApi = (id) => request.delete(`/admin/moments/${id}`)

// ---------- 管理后台：文章 ----------
export const adminGetArticlesApi = (params) => request.get('/admin/articles', { params })
export const adminGetArticleApi = (id) => request.get(`/admin/articles/${id}`)
export const adminCreateArticleApi = (data) => request.post('/admin/articles', data)
export const adminUpdateArticleApi = (id, data) => request.put(`/admin/articles/${id}`, data)
export const adminUpdateArticleStatusApi = (id, params) => request.patch(`/admin/articles/${id}/status`, null, { params })
export const adminDeleteArticleApi = (id) => request.delete(`/admin/articles/${id}`)

// ---------- 管理后台：分类 / 标签 ----------
export const adminGetCategoriesApi = () => request.get('/admin/categories')
export const adminCreateCategoryApi = (data) => request.post('/admin/categories', data)
export const adminUpdateCategoryApi = (id, data) => request.put(`/admin/categories/${id}`, data)
export const adminDeleteCategoryApi = (id) => request.delete(`/admin/categories/${id}`)

export const adminGetTagsApi = () => request.get('/admin/tags')
export const adminCreateTagApi = (data) => request.post('/admin/tags', data)
export const adminDeleteTagApi = (id) => request.delete(`/admin/tags/${id}`)

// ---------- 管理后台：评论 / 用户 / 文件 / 看板 ----------
export const adminGetCommentsApi = (params) => request.get('/admin/comments', { params })
export const adminUpdateCommentStatusApi = (id, status) => request.patch(`/admin/comments/${id}/status`, null, { params: { status } })
export const adminDeleteCommentApi = (id) => request.delete(`/admin/comments/${id}`)

export const adminGetUsersApi = (params) => request.get('/admin/users', { params })
export const adminUpdateUserStatusApi = (id, status) => request.patch(`/admin/users/${id}/status`, null, { params: { status } })

export const uploadFileApi = (file, module = 'common') => {
  const form = new FormData()
  form.append('file', file)
  form.append('module', module)
  return request.post('/files/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
export const adminGetFilesApi = (params) => request.get('/admin/files', { params })

export const adminGetDashboardApi = () => request.get('/admin/dashboard/stats')

// ---------- 公共端：音乐（山脊电台） ----------
export const musicFrontSongApi = () => request.get('/music/front')
export const musicLikedSongsApi = () => request.get('/music/songs')
export const musicSongUrlApi = (id, level = 'exhigh') => request.get(`/music/songs/${id}/url`, { params: { level } })
export const musicLyricApi = (id) => request.get(`/music/songs/${id}/lyric`)

// ---------- 管理后台：音乐（网易云） ----------
export const adminMusicStartQrApi = () => request.post('/admin/music/qr')
export const adminMusicPollQrApi = (key) => request.get(`/admin/music/qr/${key}`)
export const adminMusicAccountApi = () => request.get('/admin/music/account')
export const adminMusicLogoutApi = () => request.post('/admin/music/logout')
export const adminMusicSyncApi = () => request.post('/admin/music/sync')
export const adminMusicSongsApi = (params) => request.get('/admin/music/songs', { params })
export const adminMusicSongUrlApi = (id, level = 'exhigh') => request.get(`/admin/music/songs/${id}/url`, { params: { level } })
export const adminMusicLyricApi = (id) => request.get(`/admin/music/songs/${id}/lyric`)
export const adminMusicFrontSongApi = () => request.get('/admin/music/front')
export const adminMusicSetFrontSongApi = (songId) => request.put('/admin/music/front', { songId })
export const adminMusicClearFrontSongApi = () => request.delete('/admin/music/front')

// ---------- 相册 / 画廊 ----------
export const getGalleryPhotosApi = () => request.get('/gallery/photos')
export const adminGetGalleryPhotosApi = () => request.get('/admin/gallery/photos')
export const adminCreateGalleryPhotoApi = (data) => request.post('/admin/gallery/photos', data)
export const adminUpdateGalleryPhotoApi = (id, data) => request.put(`/admin/gallery/photos/${id}`, data)
export const adminDeleteGalleryPhotoApi = (id) => request.delete(`/admin/gallery/photos/${id}`)

// ---------- 作品 ----------
export const getProjectsApi = () => request.get('/projects')
export const adminGetProjectsApi = () => request.get('/admin/projects')
export const adminCreateProjectApi = (data) => request.post('/admin/projects', data)
export const adminUpdateProjectApi = (id, data) => request.put(`/admin/projects/${id}`, data)
export const adminDeleteProjectApi = (id) => request.delete(`/admin/projects/${id}`)

// ---------- 友链 ----------
export const getFriendLinksApi = () => request.get('/friends')
export const applyFriendLinkApi = (data) => request.post('/friends/apply', data)
export const applyFriendLogoApi = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/friends/apply/logo', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
export const adminGetFriendLinksApi = () => request.get('/admin/friends')
export const adminCreateFriendLinkApi = (data) => request.post('/admin/friends', data)
export const adminUpdateFriendLinkApi = (id, data) => request.put(`/admin/friends/${id}`, data)
export const adminDeleteFriendLinkApi = (id) => request.delete(`/admin/friends/${id}`)
export const adminGetFriendAppliesApi = () => request.get('/admin/friends/applies')
export const adminApproveFriendApplyApi = (id) => request.post(`/admin/friends/applies/${id}/approve`)
export const adminRejectFriendApplyApi = (id) => request.post(`/admin/friends/applies/${id}/reject`)
export const adminDeleteFriendApplyApi = (id) => request.delete(`/admin/friends/applies/${id}`)

// ---------- 站点设置 ----------
export const getHeroSettingApi = () => request.get('/settings/hero')
export const adminGetHeroSettingApi = () => request.get('/admin/settings/hero')
export const adminSaveHeroSettingApi = (data) => request.put('/admin/settings/hero', data)
export const getThemeSettingApi = () => request.get('/settings/theme')
export const adminGetThemeSettingApi = () => request.get('/admin/settings/theme')
export const adminSaveThemeSettingApi = (data) => request.put('/admin/settings/theme', data)
export const getAuthorSettingApi = () => request.get('/settings/author')
export const adminGetAuthorSettingApi = () => request.get('/admin/settings/author')
export const adminSaveAuthorSettingApi = (data) => request.put('/admin/settings/author', data)
export const getCarouselSettingApi = () => request.get('/settings/carousel')
export const adminGetCarouselSettingApi = () => request.get('/admin/settings/carousel')
export const adminSaveCarouselSettingApi = (data) => request.put('/admin/settings/carousel', data)
