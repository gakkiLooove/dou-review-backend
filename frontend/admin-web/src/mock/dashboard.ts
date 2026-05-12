export const metrics = [
  { label: '注册用户', value: '12,846', delta: '+12.4%', tone: 'green' },
  { label: '影评总量', value: '38,219', delta: '+8.7%', tone: 'blue' },
  { label: '待审核', value: '126', delta: '-6.1%', tone: 'orange' },
  { label: '今日举报', value: '34', delta: '+3.2%', tone: 'red' }
];

export const trendRows = [
  { day: '周一', visits: 1200, reviews: 96, reports: 18 },
  { day: '周二', visits: 1460, reviews: 132, reports: 22 },
  { day: '周三', visits: 1720, reviews: 158, reports: 19 },
  { day: '周四', visits: 1680, reviews: 146, reports: 26 },
  { day: '周五', visits: 2130, reviews: 205, reports: 31 },
  { day: '周六', visits: 2780, reviews: 286, reports: 28 },
  { day: '周日', visits: 2510, reviews: 244, reports: 24 }
];

export const emotionRows = [
  { name: '治愈', value: 26 },
  { name: '热血', value: 18 },
  { name: '悬疑', value: 21 },
  { name: '浪漫', value: 13 },
  { name: '孤独', value: 9 },
  { name: '震撼', value: 13 }
];

export const auditRows = [
  { name: '自动通过', value: 68 },
  { name: '人工复核', value: 21 },
  { name: '已驳回', value: 7 },
  { name: '待处理', value: 4 }
];

export const tasks = [
  { id: 1, title: '《看不见的客人》剧透争议复核', level: '高', owner: '内容审核组', due: '10 分钟内' },
  { id: 2, title: '新增敏感词命中规则确认', level: '中', owner: '平台运营', due: '30 分钟内' },
  { id: 3, title: '热榜影评评论区异常增长', level: '中', owner: '风控值班', due: '1 小时内' }
];
