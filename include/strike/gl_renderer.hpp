#pragma once
#include "strike/engine.hpp"
#ifndef __ANDROID__
#include <SDL.h>
#include <SDL_opengles2.h>
#else
#include <GLES2/gl2.h>
#endif
namespace strike {
class GLRenderer {
 GLuint program=0,buffer=0; GLint pos=-1,col=-1,eye=-1,angles=-1,projection=-1; GLsizei count=0;
public:
 GLRenderer(); ~GLRenderer(); GLRenderer(const GLRenderer&)=delete;
 void upload(const Scene&); void draw(const Camera&,int width,int height);
};
}
