#include "strike/engine.hpp"
#include <cmath>
#include <algorithm>
#include <limits>
namespace strike {
static Vec3 sub(Vec3 a,Vec3 b){return a+b*-1;}
static float dot(Vec3 a,Vec3 b){return a.x*b.x+a.y*b.y+a.z*b.z;}
static Vec3 cross(Vec3 a,Vec3 b){return {a.y*b.z-a.z*b.y,a.z*b.x-a.x*b.z,a.x*b.y-a.y*b.x};}
void Scene::step(float dt){for(auto& e:entities)e.position=e.position+e.velocity*dt;}
void Renderer::draw(const Scene& s,std::ostream& out,int w,int h) const {
 if(w<1||h<1)return; std::vector<char> pixels(w*h,' '); std::vector<float> depth(w*h,std::numeric_limits<float>::infinity());
 float cy=std::cos(s.camera.yaw),sy=std::sin(s.camera.yaw),cp=std::cos(s.camera.pitch),sp=std::sin(s.camera.pitch);
 float f=h*.5f/std::tan(std::clamp(s.camera.fov,10.f,150.f)*3.14159265f/360.f);
 for(int y=0;y<h;y++)for(int x=0;x<w;x++){
 float rx=(x-w*.5f)/(f*2),ry=(h*.5f-y)/f; Vec3 d{rx,ry,1};
 d={d.x,d.y*cp+d.z*sp,-d.y*sp+d.z*cp}; d={d.x*cy+d.z*sy,d.y,-d.x*sy+d.z*cy};
 for(auto& t:s.triangles){auto e1=sub(t.b,t.a),e2=sub(t.c,t.a),p=cross(d,e2);float det=dot(e1,p);if(std::abs(det)<1e-6f)continue;auto q=sub(s.camera.position,t.a);float u=dot(q,p)/det;if(u<0||u>1)continue;auto k=cross(q,e1);float v=dot(d,k)/det;if(v<0||u+v>1)continue;float z=dot(e2,k)/det;if(z>.01f&&z<depth[y*w+x]){depth[y*w+x]=z;pixels[y*w+x]=t.shade;}}
 for(auto& e:s.entities){float lo=.01f,hi=1000; float p[3]={s.camera.position.x,s.camera.position.y,s.camera.position.z},v[3]={d.x,d.y,d.z},c[3]={e.position.x,e.position.y,e.position.z}; int axis=0;
 for(int i=0;i<3;i++){float a=c[i]-e.size*.5f,b=c[i]+e.size*.5f;if(std::abs(v[i])<1e-6f){if(p[i]<a||p[i]>b){hi=-1;break;}continue;}float t=(a-p[i])/v[i],u=(b-p[i])/v[i];if(t>u)std::swap(t,u);if(t>lo){lo=t;axis=i;}hi=std::min(hi,u);}
 if(lo<=hi&&lo<depth[y*w+x]){depth[y*w+x]=lo;pixels[y*w+x]="+@#"[axis];}}
 } for(int y=0;y<h;y++){out.write(pixels.data()+y*w,w);out<<'\n';}
}
}
