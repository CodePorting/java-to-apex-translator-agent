package com.aspose.java2apex.cliprovider;

public class CLIProviderFactory {
    public static ICLIProvider createInstance() {
        String osName = System.getProperty("os.name");
        if (osName.startsWith("Windows")) {
            return new WinCLIProvider();
        }
        else if(osName.equals("Linux")){
            return new LinuxCLIProvider();
        }
        //todo Add other OS
        throw new IllegalArgumentException();
    }
}
