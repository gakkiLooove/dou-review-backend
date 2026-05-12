export type EmotionKey = 'heal' | 'burn' | 'mystery' | 'romance' | 'alone' | 'shock';

export interface EmotionOption {
  key: EmotionKey;
  label: string;
  tone: string;
  copy: string;
}

export interface MovieItem {
  id: number;
  title: string;
  originalTitle: string;
  poster: string;
  genre: string[];
  year: number;
  region: string;
  duration: string;
  director: string;
  rating: number;
  heat: number;
  emotion: EmotionKey;
  emotionLabel: string;
  quote: string;
  synopsis: string;
}

export const emotionOptions: EmotionOption[] = [
  { key: 'heal', label: '治愈', tone: '#3fbf8f', copy: '适合疲惫的一天，用温柔故事恢复秩序感。' },
  { key: 'burn', label: '热血', tone: '#f25f4c', copy: '高燃、逆转、群像，让观影情绪持续升温。' },
  { key: 'mystery', label: '悬疑', tone: '#6c63ff', copy: '跟随线索进入迷雾，在反转中重新理解人物。' },
  { key: 'romance', label: '浪漫', tone: '#ed6ea0', copy: '把未说出口的心事，交给光影里的相遇。' },
  { key: 'alone', label: '孤独', tone: '#64748b', copy: '安静、克制、留白，适合一个人慢慢看完。' },
  { key: 'shock', label: '震撼', tone: '#f59e0b', copy: '大银幕质感与强冲击叙事，留下很长的回声。' }
];

export const movies: MovieItem[] = [
  {
    id: 1,
    title: '星际穿越',
    originalTitle: 'Interstellar',
    poster: 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?auto=format&fit=crop&w=720&q=80',
    genre: ['科幻', '冒险', '家庭'],
    year: 2014,
    region: '美国 / 英国',
    duration: '169 分钟',
    director: 'Christopher Nolan',
    rating: 9.4,
    heat: 98420,
    emotion: 'shock',
    emotionLabel: '震撼',
    quote: '宏大的宇宙尺度，最终落回人与人的牵挂。',
    synopsis: '地球环境恶化后，宇航员穿越虫洞寻找人类新家园。影片以硬科幻设定承载亲情、时间与选择。'
  },
  {
    id: 2,
    title: '寻梦环游记',
    originalTitle: 'Coco',
    poster: 'https://images.unsplash.com/photo-1518895949257-7621c3c786d7?auto=format&fit=crop&w=720&q=80',
    genre: ['动画', '音乐', '家庭'],
    year: 2017,
    region: '美国',
    duration: '105 分钟',
    director: 'Lee Unkrich',
    rating: 9.1,
    heat: 76510,
    emotion: 'heal',
    emotionLabel: '治愈',
    quote: '死亡不是终点，被遗忘才是。',
    synopsis: '热爱音乐的少年进入亡灵世界，在追寻梦想的过程中重新理解家族与记忆。'
  },
  {
    id: 3,
    title: '看不见的客人',
    originalTitle: 'Contratiempo',
    poster: 'https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?auto=format&fit=crop&w=720&q=80',
    genre: ['悬疑', '犯罪', '剧情'],
    year: 2016,
    region: '西班牙',
    duration: '106 分钟',
    director: 'Oriol Paulo',
    rating: 8.8,
    heat: 64280,
    emotion: 'mystery',
    emotionLabel: '悬疑',
    quote: '每一次自证清白，都暴露出新的谎言。',
    synopsis: '企业家卷入密室谋杀案，在律师盘问中不断修正案情，真相逐层反转。'
  },
  {
    id: 4,
    title: '爱乐之城',
    originalTitle: 'La La Land',
    poster: 'https://images.unsplash.com/photo-1505686994434-e3cc5abf1330?auto=format&fit=crop&w=720&q=80',
    genre: ['爱情', '歌舞', '剧情'],
    year: 2016,
    region: '美国',
    duration: '128 分钟',
    director: 'Damien Chazelle',
    rating: 8.4,
    heat: 58990,
    emotion: 'romance',
    emotionLabel: '浪漫',
    quote: '有些相遇不以永远为结尾，却仍然照亮人生。',
    synopsis: '演员与爵士乐手在洛杉矶追梦，相爱、错过，并在想象中补完另一个结局。'
  },
  {
    id: 5,
    title: '爆裂鼓手',
    originalTitle: 'Whiplash',
    poster: 'https://images.unsplash.com/photo-1511192336575-5a79af67a629?auto=format&fit=crop&w=720&q=80',
    genre: ['剧情', '音乐'],
    year: 2014,
    region: '美国',
    duration: '107 分钟',
    director: 'Damien Chazelle',
    rating: 8.7,
    heat: 53320,
    emotion: 'burn',
    emotionLabel: '热血',
    quote: '鼓点像一次次逼近极限的心跳。',
    synopsis: '年轻鼓手在严苛导师的训练下追逐极致，天赋、控制与代价被推向临界点。'
  },
  {
    id: 6,
    title: '海边的曼彻斯特',
    originalTitle: 'Manchester by the Sea',
    poster: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=720&q=80',
    genre: ['剧情', '家庭'],
    year: 2016,
    region: '美国',
    duration: '137 分钟',
    director: 'Kenneth Lonergan',
    rating: 8.6,
    heat: 39760,
    emotion: 'alone',
    emotionLabel: '孤独',
    quote: '有些创伤不是被解决，而是被带着继续生活。',
    synopsis: '男子因兄长离世回到故乡，被迫面对家庭责任和无法愈合的往事。'
  }
];

export const getMovieById = (id: number | string) => movies.find((movie) => movie.id === Number(id)) ?? movies[0];

export const getMoviesByEmotion = (emotion: EmotionKey) => {
  const matched = movies.filter((movie) => movie.emotion === emotion);
  return matched.length ? matched : movies.slice(0, 3);
};
