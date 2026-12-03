#pragma once
#include <vector>
#include <string>
#include <ostream>
namespace strike {
struct Vec3 { float x{},y{},z{}; Vec3 operator+(Vec3 b) const {return {x+b.x,y+b.y,z+b.z};} Vec3 operator*(float s) const {return {x*s,y*s,z*s};} };
struct Triangle { Vec3 a,b,c; char shade='X'; };
struct Entity { std::string name; Vec3 position{},velocity{}; float size=1; };
struct Camera { Vec3 position{0,2,-6}; float yaw=0,pitch=0,fov=75; };
class Scene { public: std::vector<Entity> entities; std::vector<Triangle> triangles; Camera camera; void step(float dt); };
class Renderer { public: void draw(const Scene&,std::ostream&,int width=64,int height=24) const; };
}
