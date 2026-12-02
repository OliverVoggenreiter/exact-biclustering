cmake_minimum_required(VERSION 3.16)
project(bimax LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(bimax src/enumerate.cpp)
target_include_directories(bimax PUBLIC include)

add_executable(bimax_cli src/main.cpp)
target_link_libraries(bimax_cli PRIVATE bimax)

add_executable(bimax_fixtures src/fixture_test.cpp)
target_link_libraries(bimax_fixtures PRIVATE bimax)

enable_testing()
add_test(NAME fixtures COMMAND bimax_fixtures ${CMAKE_SOURCE_DIR}/../fixtures)
