import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

// Keep the dashboard link, segmented control and browser history in sync.
export function useStatusFilter(options, reload) {
  const route = useRoute()
  const router = useRouter()
  const page = route.name
  const status = computed({
    get: () => options.find(item => String(item.value) === route.query.status)?.value ?? -1,
    set: value => router.replace({
      query: { ...route.query, status: value === -1 ? undefined : String(value) }
    })
  })
  watch(status, () => {
    if (route.name === page) reload()
  })
  return status
}
