package com.learn.ecommerce.servlet;

import org.apache.catalina.Context;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;

/**
 * ENTRY POINT of the application: a normal  public static void main().
 *
 * ---------------------------------------------------------------------------
 *  Normal (external) Tomcat                 Embedded Tomcat (this project)
 * ---------------------------------------------------------------------------
 *  1. Download & install Tomcat              1. Tomcat is a Maven dependency
 *  2. Build a .war file                      2. Run main()
 *  3. Copy the .war into tomcat/webapps      3. Done – open the browser
 *  4. Start Tomcat with startup.sh
 * ---------------------------------------------------------------------------
 * Embedded = the server lives INSIDE our program instead of our program
 * living inside the server. Same Tomcat, same Servlets, same JSPs.
 */
public class Main {

    public static void main(String[] args) throws Exception {

        // 1. Create the Tomcat server object and choose the port.
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(AppConfig.PORT);

        // Tomcat needs a scratch folder for temporary files and compiled JSPs.
        tomcat.setBaseDir(new File(AppConfig.BASE_DIR, "target/tomcat").getAbsolutePath());

        // Creates the HTTP "connector" (the part that listens on the port).
        tomcat.getConnector();

        // 2. Register our web application.
        //    ""  = context path, i.e. the app is at http://localhost:8080/
        //    WEBAPP_DIR = folder with JSPs, CSS, images and WEB-INF/web.xml
        Context ctx = tomcat.addWebapp("", AppConfig.WEBAPP_DIR.getAbsolutePath());

        // 3. In a .war file, compiled classes are in WEB-INF/classes.
        //    Here they are in target/classes, so we "mount" that folder at
        //    /WEB-INF/classes. Now Tomcat finds our @WebServlet / @WebListener
        //    annotations exactly as it would in a real .war.
        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(
                resources, "/WEB-INF/classes", AppConfig.CLASSES_DIR.getAbsolutePath(), "/"));
        ctx.setResources(resources);

        // 4. Start the server and keep main() alive until Ctrl+C.
        tomcat.start();

        System.out.println();
        System.out.println("==============================================");
        System.out.println("  Mini Shop is running!");
        System.out.println("  Open:      http://localhost:" + AppConfig.PORT + "/");
        System.out.println("  Database:  " + AppConfig.DB_FILE.getAbsolutePath());
        System.out.println("  Stop:      press Ctrl+C");
        System.out.println("==============================================");

        tomcat.getServer().await();
    }
}
