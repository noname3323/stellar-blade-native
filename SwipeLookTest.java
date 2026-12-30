package dev.nxnative.android;
public final class SwipeLookTest {
    public static void main(String[] args) {
        SwipeLook m = new SwipeLook();
        if (m.move(1,20,20,10,1,1)) throw new AssertionError("unowned move");
        m.begin(3,100,100,100);
        if (m.move(4,200,200,116,1,1)) throw new AssertionError("other finger stole camera");
        m.move(3,112,94,120,1,1);
        if (Math.abs(m.x-.5f)>.001 || Math.abs(m.y+.25f)>.001) throw new AssertionError("relative velocity/sign");
        m.move(3,112,94,140,1,1);
        if (m.x!=0 || m.y!=0) throw new AssertionError("stationary drift");
        m.move(3,10000,10000,141,1,3);
        if (Math.hypot(m.x,m.y)>1.00001) throw new AssertionError("diagonal saturation");
        m.centre(); if (m.pointer!=3 || m.x!=0 || m.y!=0) throw new AssertionError("idle release");
        m.end(); if(m.pointer!=-1) throw new AssertionError("finger release");
        m.begin(2,0,0,0); m.move(2,12,0,20,2,1); float density=m.x;
        m.end(); m.begin(2,0,0,0); m.move(2,12,0,20,1,.5f);
        if(Math.abs(density-m.x)>.001) throw new AssertionError("density/sensitivity");
        System.out.println("PASS: ownership, relative motion, stationary stop, diagonal clamp, idle/release, density and sensitivity");
    }
}
