package com.tummosoft;

import anywheresoftware.b4a.AbsObjectWrapper;
import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.BA.Author;
import anywheresoftware.b4a.BA.Events;
import anywheresoftware.b4a.BA.ShortName;
import anywheresoftware.b4a.BA.Version;
import anywheresoftware.b4a.objects.collections.List;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@ShortName("Thread")
@Version(1.22f)
public class Threading {

    private static final double version = 1.1D;
    private int priority = 5;
    private BA ba;
    private String event;
    private String error = "";
    private Exception exception;
    private int taskId = 0;
    private String name;
    private Thread t;

    public void Initialise(BA processBA, String eventname) {
        this.ba = processBA;
        this.name = eventname;
    }

    public void Start(String methodName) {
        t = new Thread(() -> {
            try {
                Method m = Class.forName(ba.className).getDeclaredMethod("_" + methodName);
                m.setAccessible(true);
                m.invoke(null); // null vì method static    

            } catch (Exception e) {
                BA.LogError(e.getMessage());
                BA.LogError(e.toString());
            }
        });

        t.start();

    }

    private Object result = null;

    public Object Start2(String methodName, String parameterTypes, Object arg) {

        result = null;

        Thread t = new Thread(() -> {
            try {
                Method m = null;
                Class<?> clazz = Class.forName(ba.className);

                if (parameterTypes.contains("string")) {
                    m = clazz.getDeclaredMethod("_" + methodName, String.class);
                } else if (parameterTypes.contains("int")) {
                    m = clazz.getDeclaredMethod("_" + methodName, int.class);
                } else if (parameterTypes.contains("long")) {
                    m = clazz.getDeclaredMethod("_" + methodName, long.class);
                } else if (parameterTypes.contains("float")) {
                    m = clazz.getDeclaredMethod("_" + methodName, float.class);
                }

                m.setAccessible(true);
                Object instance = clazz.getDeclaredConstructor().newInstance();
                result = m.invoke(instance, arg);

            } catch (Exception e) {
                BA.LogError(e.toString());
            }
        });

        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        return result;
    }

    public void setDaemon(boolean value) {
        t.setDaemon(value);
    }

    public boolean isAlive() {
        return t.isAlive();
    }

    public void setPriority(int value) {
        t.setPriority(value);
    }

    public void setName(String value) {
        t.setName(value);
    }

    public String getName() {
        return t.getName();
    }

}
