#include "game.hpp"
int main(){Game g;for(int i=0;i<120;i++)g.step(1.f/120,0,false);return g.p.z>5&&g.falls==0?0:1;}
