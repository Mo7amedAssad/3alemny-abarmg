import { Routes } from '@angular/router';

import { RoutePlaceholder } from './route-placeholder';

export const routes: Routes = [
  { path:'',component:RoutePlaceholder },
  { path:'courses',component:RoutePlaceholder },
  { path:'courses/:slug',component:RoutePlaceholder },
  { path:'exams',component:RoutePlaceholder },
  { path:'exams/:slug',component:RoutePlaceholder },
  { path:'reference',component:RoutePlaceholder },
  { path:'reference/:slug',component:RoutePlaceholder },
  { path:'practice',component:RoutePlaceholder },
  { path:'**',redirectTo:'' }
];
