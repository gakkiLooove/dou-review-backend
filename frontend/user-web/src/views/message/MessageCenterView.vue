<template>
  <div class="message-center page-shell">
    <section class="dream-panel message-head">
      <div>
        <span class="kicker">MESSAGE REEL</span>
        <h1>消息中心</h1>
        <p>互动、审核和系统消息都会在这里沉淀。</p>
      </div>
      <div class="head-actions">
        <el-tag type="warning" size="large">未读 {{ unreadCount }}</el-tag>
        <el-popconfirm
          title="删除后这些已读消息将不再显示，确认清空吗？"
          confirm-button-text="清空"
          cancel-button-text="取消"
          @confirm="clearRead"
        >
          <template #reference>
            <el-button :disabled="readCount === 0" :loading="clearingRead">清空已读</el-button>
          </template>
        </el-popconfirm>
      </div>
    </section>

    <section class="message-list">
      <article v-for="item in notifications" :key="item.id" class="dream-panel message-card" :class="{ unread: !item.read }">
        <div>
          <span>{{ item.type }}</span>
          <h2>{{ item.title }}</h2>
          <p>{{ item.content }}</p>
          <em>{{ item.createdAt?.slice(0, 10) }}</em>
        </div>
        <div class="message-actions">
          <el-button v-if="!item.read" type="primary" plain :loading="busyIds.has(item.id)" @click="markRead(item.id)">标记已读</el-button>
          <template v-else>
            <el-tag type="success">已读</el-tag>
            <el-popconfirm
              title="删除后这条消息将不再显示，确认删除吗？"
              confirm-button-text="删除"
              cancel-button-text="取消"
              @confirm="deleteRead(item.id)"
            >
              <template #reference>
                <el-button type="danger" plain :loading="busyIds.has(item.id)">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </div>
      </article>
      <el-empty v-if="notifications.length === 0" description="暂无消息" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { clearReadNotificationsApi, deleteReadNotificationApi, markNotificationReadApi, queryNotificationsApi, queryUnreadCountApi } from '@/api/modules/notification';
import type { NotificationVO } from '@/api/types';

const notifications = ref<NotificationVO[]>([]);
const unreadCount = ref(0);
const busyIds = ref<Set<number>>(new Set());
const clearingRead = ref(false);
const readCount = computed(() => notifications.value.filter((item) => item.read).length);

const loadMessages = async () => {
  const [listRes, unreadRes] = await Promise.all([queryNotificationsApi(), queryUnreadCountApi()]);
  notifications.value = listRes.data.code === 0 && listRes.data.data ? listRes.data.data : [];
  unreadCount.value = unreadRes.data.code === 0 ? unreadRes.data.data : 0;
};

const markRead = async (id: number) => {
  setBusy(id, true);
  try {
    const res = await markNotificationReadApi(id);
    if (res.data.code === 0) {
      ElMessage.success('已标记为已读');
      await loadMessages();
    }
  } finally {
    setBusy(id, false);
  }
};

const deleteRead = async (id: number) => {
  setBusy(id, true);
  try {
    const res = await deleteReadNotificationApi(id);
    if (res.data.code === 0) {
      ElMessage.success('已删除消息');
      await loadMessages();
    } else {
      ElMessage.error(res.data.message || '删除失败');
    }
  } finally {
    setBusy(id, false);
  }
};

const clearRead = async () => {
  clearingRead.value = true;
  try {
    const res = await clearReadNotificationsApi();
    if (res.data.code === 0) {
      ElMessage.success(res.data.data ? `已清空 ${res.data.data} 条已读消息` : '暂无已读消息可清空');
      await loadMessages();
    } else {
      ElMessage.error(res.data.message || '清空失败');
    }
  } finally {
    clearingRead.value = false;
  }
};

const setBusy = (id: number, busy: boolean) => {
  const next = new Set(busyIds.value);
  if (busy) {
    next.add(id);
  } else {
    next.delete(id);
  }
  busyIds.value = next;
};

onMounted(loadMessages);
</script>

<style scoped>
.message-center {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.message-head,
.message-card {
  padding: 24px;
}

.message-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
}

.head-actions,
.message-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  justify-content: flex-end;
}

.kicker {
  color: #cffafe;
  font-weight: 900;
  letter-spacing: 2px;
}

.message-head h1 {
  margin: 14px 0 8px;
  font-size: clamp(42px, 7vw, 82px);
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.message-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
}

.message-card.unread {
  border-color: rgba(253,230,138,0.45);
}

.message-card span,
.message-card em {
  color: #fef3c7;
  font-style: normal;
}

.message-card h2 {
  margin: 8px 0;
}

.message-card p {
  color: rgba(248,251,255,0.72);
}

@media (max-width: 720px) {
  .message-head,
  .message-card {
    align-items: flex-start;
    flex-direction: column;
  }

  .head-actions,
  .message-actions {
    justify-content: flex-start;
  }
}
</style>
