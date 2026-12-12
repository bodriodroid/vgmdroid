cmake_minimum_required(VERSION 3.22.1)
project(vgmtrans_android LANGUAGES C CXX)
set(CMAKE_POSITION_INDEPENDENT_CODE ON)

set(ENABLE_UI_QT OFF CACHE BOOL "" FORCE)
set(ENABLE_SHELL OFF CACHE BOOL "" FORCE)
set(INSTALL_SHELL OFF CACHE BOOL "" FORCE)

get_filename_component(VGMTRANS_ROOT "${CMAKE_CURRENT_LIST_DIR}/../../../../.." ABSOLUTE)
# The root project uses CMAKE_SOURCE_DIR for its module directory. Because it is
# included as a subdirectory, point CMake at the repository modules explicitly.
list(PREPEND CMAKE_MODULE_PATH "${VGMTRANS_ROOT}/cmake")
add_subdirectory("${VGMTRANS_ROOT}" "${CMAKE_BINARY_DIR}/vgmtrans-core" EXCLUDE_FROM_ALL)

add_library(vgmtrans_android SHARED native-lib.cpp)
target_include_directories(vgmtrans_android PRIVATE "${VGMTRANS_ROOT}/src/main")
target_compile_features(vgmtrans_android PRIVATE cxx_std_20)
target_compile_options(vgmtrans_android PRIVATE -fexceptions -frtti)
target_link_libraries(vgmtrans_android PRIVATE vgmtranscore log)
