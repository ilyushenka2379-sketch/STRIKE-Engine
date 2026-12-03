#pragma once
#include "strike/engine.hpp"
#include <cmath>
#include <algorithm>
using namespace strike;
struct Ramp{float start,end,center,base;};
struct Game{
 Scene scene;  std::vector<Ramp> ramps{{0,38,0,12},{42,80,2,7},{84,122,-1,2}}; Vec3 p,v; float elapsed=0,best=0; bool finished=false; int falls=0;
 void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,char ch){scene.triangles.push_back({a,b,c,ch});scene.triangles.push_back({a,c,d,ch});}
 float height(Ramp r,float x,float z){return r.base-.10f*(z-r.start)-.65f*std::abs(x-r.center);}
 Game(){for(auto r:ramps)for(int side:{-1,1})for(int i=0;i<19;i++){float z=r.start+2*i,zz=z+2,x=r.center+side*7;quad({r.center,height(r,r.center,z),z},{x,height(r,x,z),z},{x,height(r,x,zz),zz},{r.center,height(r,r.center,zz),zz},i%2?(side<0?'#':'='):(side<0?'%':'-'));}quad({-9,-3,122},{9,-3,122},{9,-3,137},{-9,-3,137},'+');reset();}
 void reset(){p={-2,11.2f,1};v={0,0,10};elapsed=0;finished=false;}
 void step(float dt,int steer,bool boost){if(finished)return;elapsed+=dt;v.x=std::clamp(v.x+steer*12*dt,-8.f,8.f);if(!steer)v.x*=std::pow(.5f,dt);v.z=std::clamp(v.z+(boost?5.f:1.f)*dt,8.f,25.f);v.y-=9.8f*dt;auto old=p;p=p+v*dt;for(auto r:ramps){if(p.z<r.start||p.z>r.end||std::abs(p.x-r.center)>7)continue;float h=height(r,p.x,p.z)+.6f;if(p.y<=h&&old.y>=h-.9f){p.y=h;v.y=-.10f*v.z-.65f*(p.x<r.center?-1:1)*v.x;v.z=std::min(25.f,v.z+4*dt);}}if(p.z>=122&&p.z<=137&&std::abs(p.x)<9&&p.y>=-5){finished=true;if(!best||elapsed<best)best=elapsed;}if(p.y<-14||p.z>140){falls++;reset();}}
};
