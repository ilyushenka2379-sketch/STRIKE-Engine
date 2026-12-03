#include "strike/engine.hpp"
#include <iostream>
#include <sstream>
#include <cmath>
int main(int argc,char** argv){strike::Scene s;s.entities={{"Cube",{0,1,3},{},2},{"Left",{-3,1,5},{},2},{"Right",{3,1,5},{},2}};strike::Renderer r;
if(argc>1&&std::string(argv[1])=="--test"){s.entities[0].velocity={1,0,0};s.step(.5f);std::ostringstream o;r.draw(s,o);return std::abs(s.entities[0].position.x-.5f)<.001f&&o.str().find('#')!=std::string::npos?0:1;}
std::string cmd;do{std::cout<<"\x1b[2J\x1b[HSTRIKE Engine 0.1 | CPU 3D preview\n";r.draw(s,std::cout);std::cout<<"WASD move, J/L turn, I/K look, Q quit (Enter after key)\n> "<<std::flush;if(!std::getline(std::cin,cmd))break;auto& c=s.camera;float a=c.yaw; if(cmd=="w")c.position=c.position+strike::Vec3{std::sin(a),0,std::cos(a)}*.5f;if(cmd=="s")c.position=c.position+strike::Vec3{std::sin(a),0,std::cos(a)}*-.5f;if(cmd=="a")c.position=c.position+strike::Vec3{std::cos(a),0,-std::sin(a)}*-.5f;if(cmd=="d")c.position=c.position+strike::Vec3{std::cos(a),0,-std::sin(a)}*.5f;if(cmd=="j")c.yaw-=.15f;if(cmd=="l")c.yaw+=.15f;if(cmd=="i")c.pitch+=.1f;if(cmd=="k")c.pitch-=.1f;}while(cmd!="q");}
