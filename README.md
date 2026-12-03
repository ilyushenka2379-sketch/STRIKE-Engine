STRIKE Engine 0.2 / Surf 0.2

Termux: pkg install x11-repo; pkg install clang cmake pkg-config sdl2 mesa termux-x11-nightly unzip
Install the matching Termux:X11 Android companion app separately.
Run termux-x11 :0 in background, open the X11 app, then export DISPLAY=:0.
Build: cmake -S . -B build && cmake --build build -j4
Run: ./build/strike_surf
If EGL fails, try LIBGL_ALWAYS_SOFTWARE=1 ./build/strike_surf.
A/D steer, W boost, R restart, Q quit. Drag mouse to look. Bottom left two rectangles steer, bottom right boosts. Speed and time in window title. Touch support depends on X11 input mode.
Physics test without graphics: cmake -S . -B testbuild -DSTRIKE_GRAPHICS=OFF && cmake --build testbuild && ctest --test-dir testbuild.
Graphics requires SDL2 and GLES2 development files. No APK, model importer or dynamic shadows yet.
