/**
 * 景点模拟数据 - 当后端不可用时的降级数据
 * 与 Home.vue、Attractions.vue 中的景点 ID 对应
 */
export interface AttractionDetail {
  id: number
  name: string
  location: string
  price: number
  image: string
  sales?: number
  rating?: number
  description?: string
  originalPrice?: number
}

export const ATTRACTIONS_FALLBACK: AttractionDetail[] = [
  {
    id: 1,
    name: '黄山风景区',
    location: '安徽省黄山市',
    price: 190,
    image: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800',
    sales: 1234,
    rating: 4.8,
    description:
      '<p>黄山，位于安徽省黄山市，原名黟山，唐朝时更名为黄山，取自"黄帝之山"之意。黄山是世界自然和文化双重遗产，世界地质公园，中国十大名胜古迹之一，国家5A级旅游景区。以奇松、怪石、云海、温泉、冬雪"五绝"著称于世，拥有"天下第一奇山"之称。</p>'
  },
  {
    id: 2,
    name: '九寨沟',
    location: '四川省阿坝州',
    price: 310,
    image: 'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800',
    sales: 856,
    rating: 4.9,
    description: '<p>世界自然遗产，以"九寨归来不看水"而闻名。九寨沟位于四川省阿坝藏族羌族自治州，因有九个藏族村寨而得名。景区内有树正沟、日则沟、则查洼沟三条主沟，分布着大小海子114个，瀑布17个，形成了独特的高山湖泊和瀑布景观。</p>'
  },
  {
    id: 3,
    name: '西湖',
    location: '浙江省杭州市',
    price: 0,
    image: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800',
    sales: 2345,
    rating: 4.7,
    description:
      '<p>中国著名的风景游览胜地，世界文化遗产。西湖位于浙江省杭州市西面，以秀丽的湖光山色和众多的名胜古迹闻名中外，被誉为"人间天堂"。西湖十景各擅其胜，组合在一起又能代表古代西湖胜景精华。</p>'
  },
  {
    id: 4,
    name: '张家界',
    location: '湖南省张家界市',
    price: 228,
    image: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800',
    sales: 987,
    rating: 4.6,
    description:
      '<p>世界自然遗产，以奇特的石英砂岩峰林地貌著称。张家界国家森林公园是中国第一个国家森林公园，园内有黄石寨、金鞭溪、袁家界等著名景点，电影《阿凡达》中的哈利路亚山原型即取景于此。</p>'
  },
  {
    id: 5,
    name: '丽江古城',
    location: '云南省丽江市',
    price: 50,
    image: 'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800',
    sales: 1523,
    rating: 4.8,
    description:
      '<p>世界文化遗产，中国保存最完整的少数民族古城之一。丽江古城始建于宋末元初，以四方街为中心，街道依山傍水，铺满红色角砾岩，有着"高原姑苏"的美誉。古城内小桥流水，纳西族传统文化浓郁。</p>'
  },
  {
    id: 6,
    name: '桂林山水',
    location: '广西省桂林市',
    price: 210,
    image: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800',
    sales: 1120,
    rating: 4.9,
    description:
      '<p>桂林山水甲天下，以山青、水秀、洞奇、石美而闻名。漓江风光、象鼻山、叠彩山、七星岩等景观独具特色。乘船游漓江，两岸奇峰罗列，绿水萦回，如诗如画。</p>'
  },
  {
    id: 7,
    name: '泰山',
    location: '山东省泰安市',
    price: 115,
    image: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800',
    sales: 1890,
    rating: 4.7,
    description:
      '<p>五岳之首，世界文化与自然双重遗产。泰山被古人视为"直通帝座"的天堂，成为百姓崇拜、帝王告祭的神山。有"泰山安，四海皆安"之说。日出、云海玉盘、晚霞夕照、黄河金带为泰山四大奇观。</p>'
  },
  {
    id: 8,
    name: '鼓浪屿',
    location: '福建省厦门市',
    price: 100,
    image: 'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=800',
    sales: 2100,
    rating: 4.6,
    description:
      '<p>世界文化遗产，素有"海上花园"之誉。鼓浪屿位于厦门岛西南隅，与厦门岛隔海相望。岛上气候宜人，四季如春，无车马喧嚣，处处鸟语花香，被誉为"钢琴之岛"、"音乐之乡"。</p>'
  }
]

export function getAttractionById(id: number | string): AttractionDetail | undefined {
  const numId = typeof id === 'string' ? parseInt(id, 10) : id
  return ATTRACTIONS_FALLBACK.find((a) => a.id === numId)
}
