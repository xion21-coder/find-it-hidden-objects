/* Find It v2 — stage data. One animal species per stage.
   targets: [x, y, radius] in image pixels. Add stages at the end; the app reads this file only. */
const STAGES = [
  {
    n: 1,
    name: { ko: '숲속 연못', en: 'Forest Pond' },
    animal: { ko: '토끼', en: 'rabbit' },
    animalPl: { ko: '토끼', en: 'rabbits' },
    emoji: '🐰',
    img: '8-s1.jpg',
    icon: '7-icon_rabbit.png',
    w: 1728, h: 1152,
    targets: [
      [1505, 385, 45], [615, 452, 36], [705, 495, 35], [455, 508, 40],
      [918, 470, 38], [1158, 478, 40], [62, 632, 40], [512, 558, 32],
      [422, 895, 40], [708, 848, 35], [980, 895, 45], [1228, 798, 50],
      [1392, 1005, 45]
    ],
    decoys: []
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
