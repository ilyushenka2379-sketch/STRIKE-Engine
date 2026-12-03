#include <cmath>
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
static strike::GLRenderer* editorRenderer=nullptr;
extern "C" JNIEXPORT void JNICALL Java_org_strike_engine_EditorActivity_setup(JNIEnv*,jclass){editorRenderer=new strike::GLRenderer();}
extern "C" JNIEXPORT void JNICALL Java_org_strike_engine_EditorActivity_mesh(JNIEnv* env,jclass,jfloatArray arr){if(!editorRenderer)return;strike::Scene s;auto n=env->GetArrayLength(arr);auto a=env->GetFloatArrayElements(arr,nullptr);if(!a)return;for(int i=0;i+8<n;i+=9)s.triangles.push_back({{a[i],a[i+1],a[i+2]},{a[i+3],a[i+4],a[i+5]},{a[i+6],a[i+7],a[i+8]},'#'});env->ReleaseFloatArrayElements(arr,a,JNI_ABORT);editorRenderer->upload(s);}
extern "C" JNIEXPORT void JNICALL Java_org_strike_engine_EditorActivity_draw(JNIEnv*,jclass,jint w,jint h,jfloat yaw,jfloat pitch,jfloat distance){if(!editorRenderer)return;strike::Camera c;c.yaw=yaw;c.pitch=pitch;c.position={-distance*std::sin(yaw)*std::cos(pitch),-distance*std::sin(pitch),-distance*std::cos(yaw)*std::cos(pitch)};editorRenderer->draw(c,w,h);}
