package com.floatingapps;

interface IShell {
    // Transaction code reserved by Shizuku for stopping a user service.
    void destroy() = 16777114;
    String run(String command) = 1;
}
