<template>
  <el-button link type="primary" size="small" @click="$router.push(`/admin/articles/edit/${row.id}`)">
    编辑
  </el-button>
  <el-button v-if="row.status === 0" link type="success" size="small" @click="$emit('status', 1)">
    发布
  </el-button>
  <el-button v-else link type="warning" size="small" @click="$emit('status', 0)">
    下架
  </el-button>
  <el-button link size="small" @click="$emit('pin')">
    {{ row.isTop === 1 ? '取消置顶' : '置顶' }}
  </el-button>
  <el-popconfirm title="确认删除这篇文章？" @confirm="$emit('remove')">
    <template #reference>
      <el-button link type="danger" size="small">删除</el-button>
    </template>
  </el-popconfirm>
</template>

<script setup>
defineProps({ row: { type: Object, required: true } })
defineEmits(['status', 'pin', 'remove'])
</script>
