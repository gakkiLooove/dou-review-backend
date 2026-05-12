export const reportRows = [
  {
    id: 9001,
    target: '影评《反转不是技巧，是叙事信用的回收》',
    type: '剧透争议',
    risk: '高',
    status: '待复核',
    reporter: 'movie_fan_28',
    summary: '用户认为正文提前揭示关键反转，影响未观影用户体验。',
    createdAt: '2026-04-29 13:42'
  },
  {
    id: 9002,
    target: '短评：过度拉踩同类型影片',
    type: '引战攻击',
    risk: '中',
    status: '处理中',
    reporter: '匿名用户',
    summary: '评论区出现针对导演和演员的攻击性表达。',
    createdAt: '2026-04-29 12:18'
  },
  {
    id: 9003,
    target: '用户主页：异常刷赞',
    type: '异常行为',
    risk: '中',
    status: '待处理',
    reporter: '系统规则',
    summary: '同一 IP 段短时间内对多篇影评连续点赞。',
    createdAt: '2026-04-29 11:07'
  }
];

export const reviewRows = [
  {
    id: 301,
    title: '时间不是敌人，遗忘才是',
    movie: '星际穿越',
    author: '银幕观察员',
    emotion: '震撼',
    rating: 9.6,
    sensitive: '无',
    spoiler: '否',
    status: '已发布'
  },
  {
    id: 302,
    title: '反转不是技巧，是叙事信用的回收',
    movie: '看不见的客人',
    author: '悬疑拆解者',
    emotion: '悬疑',
    rating: 8.9,
    sensitive: '剧透风险',
    spoiler: '是',
    status: '待复核'
  },
  {
    id: 303,
    title: '被记住，就是另一种回家',
    movie: '寻梦环游记',
    author: '暖光放映室',
    emotion: '治愈',
    rating: 9.3,
    sensitive: '无',
    spoiler: '否',
    status: '已发布'
  }
];
