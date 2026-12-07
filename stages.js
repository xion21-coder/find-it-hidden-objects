/* Find It v2 — stage data. One animal species per stage.
   targets: [x, y, radius] in image pixels. Add stages at the end; the app reads this file only. */
const STAGES = [
  {
    n: 1,
    name: { ko: '숲속 연못', en: 'Forest Pond' },
    animal: { ko: '토끼', en: 'rabbit' },
    animalPl: { ko: '토끼', en: 'rabbits' },
    emoji: '🐰',
    img: '1-s1v4a.jpg',
    icon: '7-icon_rabbit.png',
    w: 1792, h: 1008,
    targets: [
      [480, 78, 38], [357, 420, 38], [190, 585, 38], [1074, 378, 38],
      [1521, 487, 38], [1620, 610, 38], [407, 692, 38], [617, 734, 38],
      [812, 844, 38], [172, 969, 38], [1336, 792, 38], [1441, 802, 38],
      [1226, 866, 38], [1662, 868, 38]
    ],
    decoys: [[100, 300, 45], [1181, 140, 45], [1576, 272, 45], [1416, 666, 45]]
  },
  {
    n: 2,
    name: { ko: '지중해 마을 골목', en: 'Sunny Village Alley' },
    animal: { ko: '고양이', en: 'cat' },
    animalPl: { ko: '고양이', en: 'cats' },
    emoji: '🐱',
    img: '2-s2v3.jpg',
    icon: '2-icon_cat.png',
    w: 1792, h: 1008,
    targets: [
      [320, 80, 60], [625, 135, 30], [390, 425, 40], [1351, 170, 40],
      [1616, 105, 55], [420, 689, 55], [835, 599, 45], [1106, 609, 55],
      [1296, 714, 50], [100, 839, 50], [991, 854, 55], [1501, 814, 55]
    ],
    decoys: [[465, 894, 50], [720, 759, 45], [1161, 759, 45]]
  },
  {
    n: 3,
    name: { ko: '가을 참나무 숲', en: 'Autumn Oak Forest' },
    animal: { ko: '다람쥐', en: 'squirrel' },
    animalPl: { ko: '다람쥐', en: 'squirrels' },
    emoji: '🐿️',
    img: '3-s3v3.jpg',
    icon: '2-icon_squirrel.png',
    w: 1792, h: 1008,
    targets: [
      [340, 185, 55], [610, 360, 45], [1176, 225, 50], [1606, 390, 45],
      [390, 584, 50], [165, 669, 50], [550, 794, 50], [185, 919, 50],
      [802, 540, 40], [1230, 580, 40], [1381, 709, 55], [1651, 649, 50],
      [1106, 814, 50], [1536, 824, 55]
    ],
    decoys: [[285, 774, 55], [790, 600, 50], [845, 799, 55], [1286, 914, 55]]
  }
];
