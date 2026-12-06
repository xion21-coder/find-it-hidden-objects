/* Find It v2 — stage data. One animal species per stage.
   targets: [x, y, radius] in image pixels. Add stages at the end; the app reads this file only. */
const STAGES = [
  {
    n: 1,
    name: { ko: '숲속 연못', en: 'Forest Pond' },
    animal: { ko: '토끼', en: 'rabbit' },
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
  }
];
