<template>
  <div class="message-center page-shell">
    <section class="dream-panel message-head">
      <div>
        <span class="kicker">MESSAGE REEL</span>
        <h1>消息中心</h1>
        <p>互动、审核和系统消息都会在这里沉淀。</p>
      </div>
      <el-tag type="warning" size="large">未读 {{ unreadCount }}</el-tag>
    </section>

    <section class="message-list">
      <article v-for="item in notifications" :key="item.id" class="dream-panel message-card" :class="{ unread: !item.read }">
        <div>
          <span>{{ item.type }}</span>
          <h2>{{ item.title }}</h2>
          <p>{{ item.content }}</p>
          <em>{{ item.createdAt?.slice(0, 10) }}</em>
        </div>
        <el-button v-if="!item.read" type="primary" plain @click="markRead(item.id)">标记已读</el-button>
        <el-button v-else disabled>已读</el-button>
      </article>
      <el-empty v-if="notifications.length === 0" description="暂无消息" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { markNotificationReadApi, queryNotificationsApi, queryUnreadCountApi } from '@/api/modules/notification';
import type { NotificationVO } from '@/api/types';

const notifications = ref<NotificationVO[]>([]);
const unreadCount = ref(0);

const loadMessages = async () => {
  const [listRes, unreadRes] = await Promise.all([queryNotificationsApi(), queryUnreadCountApi()]);
  notifications.value = listRes.data.code === 0 && listRes.data.data ? listRes.data.data : [];
  unreadCount.value = unreadRes.data.code === 0 ? unreadRes.data.data : 0;
};

const markRead = async (id: number) => {
  const res = await markNotificationReadApi(id);
  if (res.data.code === 0) {
    ElMessage.success('已标记为已读');
    await loadMessages();
  }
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
</style>
