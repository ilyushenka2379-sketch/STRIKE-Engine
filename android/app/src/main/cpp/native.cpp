#include <jni.h>
#include <chrono>
#include <memory>
#include "game.hpp"
#include "strike/gl_renderer.hpp"
static Game game;
static strike::GLRenderer* renderer=nullptr;
static float yaw=0,pitch=-.18f;
static double accumulator=0;
static auto last=std::chrono::steady_clock::now();
extern "C" JNIEXPORT void JNICALL Java_org_strike_engine_MainActivity_init(JNIEnv*,jclass){
 // Previous GL context is gone; do not delete its GL names in the new context.
 renderer=new strike::GLRenderer(); renderer->upload(game.scene); last=std::chrono::steady_clock::now(); accumulator=0;
}
extern "C" JNIEXPORT void JNICALL Java_org_strike_engine_MainActivity_frame(JNIEnv*,jclass,jint w,jint h,jint steer,jboolean boost,jfloat dx,jfloat dy,jboolean reset){
 if(!renderer)return; if(reset){game.reset();yaw=0;pitch=-.18f;}
 yaw=std::clamp(yaw+dx*.003f,-1.2f,1.2f);pitch=std::clamp(pitch-dy*.003f,-1.f,.7f);
 auto now=std::chrono::steady_clock::now();accumulator+=std::min(.1,std::chrono::duration<double>(now-last).count());last=now;
 while(accumulator>=1./120){game.step(1.f/120,steer,boost);accumulator-=1./120;}
 game.scene.camera.position=game.p+Vec3{0,1.4f,0};game.scene.camera.yaw=yaw;game.scene.camera.pitch=pitch;renderer->draw(game.scene.camera,w,h);
}
#include <cstdio>
extern "C" JNIEXPORT jstring JNICALL Java_org_strike_engine_MainActivity_stats(JNIEnv* env,jclass){char buf[160];std::snprintf(buf,sizeof(buf),"%.0f u/s   |   %.1f s   |   Falls %d%s",std::hypot(game.v.x,game.v.z),game.elapsed,game.falls,game.finished?"   FINISH":"");return env->NewStringUTF(buf);}
