/* Find It v2 — stage data. One animal species per stage.
   targets: [x, y, radius] in image pixels. Add stages at the end; the app reads this file only. */
const STAGES = [
  {
    n: 1,
    name: { ko: '숲속 연못', en: 'Forest Pond' },
    animal: { ko: '토끼', en: 'rabbit' },
    animalPl: { ko: '토끼', en: 'rabbits' },
    emoji: '🐰',
    img: '2-s1v2.jpg',
    icon: '7-icon_rabbit.png',
    w: 1728, h: 1152,
    targets: [
      [95, 485, 40], [212, 585, 40], [415, 505, 40], [605, 400, 55],
      [1417, 415, 45], [1307, 490, 40], [260, 754, 45], [590, 1034, 45],
      [1027, 729, 40], [1232, 655, 45], [1407, 619, 50], [1137, 934, 50],
      [860, 1040, 40], [1352, 1049, 45]
    ],
    decoys: [[1630, 515, 60], [180, 944, 55], [1342, 864, 55]]
  },
  {
    n: 2,
    name: { ko: '지중해 마을 골목', en: 'Sunny Village Alley' },
    animal: { ko: '고양이', en: 'cat' },
    animalPl: { ko: '고양이', en: 'cats' },
    emoji: '🐱',
    img: '1-s2.jpg',
    icon: '2-icon_cat.png',
    w: 1728, h: 1152,
    targets: [
      [400, 70, 55], [188, 502, 48], [548, 533, 55], [1353, 92, 58], [1325, 410, 50], [1573, 553, 55], [217, 798, 50], [390, 1008, 48], [578, 986, 55], [1078, 675, 48], [1308, 720, 58], [1385, 905, 45], [1508, 958, 55]
    ],
    decoys: []
  },
  {
    n: 3,
    name: { ko: '가을 참나무 숲', en: 'Autumn Oak Forest' },
    animal: { ko: '다람쥐', en: 'squirrel' },
    animalPl: { ko: '다람쥐', en: 'squirrels' },
    emoji: '🐿️',
    img: '1-s3.jpg',
    icon: '2-icon_squirrel.png',
    w: 1728, h: 1152,
    targets: [
      [480, 265, 50], [800, 160, 45], [215, 605, 50], [1253, 225, 42], [1338, 225, 42], [1083, 465, 45], [913, 545, 48], [200, 920, 55], [600, 860, 50], [1268, 700, 50], [1098, 810, 45], [1483, 710, 48], [993, 950, 55]
    ],
    decoys: []
  }
];
