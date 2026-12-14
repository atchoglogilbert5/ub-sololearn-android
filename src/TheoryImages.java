package com.ub.sololearn;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;

final class TheoryImages {
    private static final String BASE="https://raw.githubusercontent.com/atchoglogilbert5/ub-sololearn-android/main/theory-visuals/";
    private static final int LIMIT=128*1024;
    private static final long TTL=30L*60L*1000L;
    static String load(File cache,int feature,int step) throws IOException {
        File dir=new File(cache,"theory-diagrams");
        if(!dir.isDirectory()&&!dir.mkdirs()&&!dir.isDirectory()) throw new IOException("Cache unavailable");
        String name=feature+"-"+step+".svg";
        File file=new File(dir,name);
        String cached=null;
        if(file.isFile()) {
            try(InputStream in=new FileInputStream(file)) {cached=read(in);height(cached);}
            catch(IOException invalid){cached=null;}
            if(cached!=null&&System.currentTimeMillis()-file.lastModified()<TTL)return cached;
        }
        try {
            HttpURLConnection connection=(HttpURLConnection)new URL(BASE+name).openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(7000);
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            try {
                if(connection.getResponseCode()!=200)throw new IOException("Diagram unavailable");
                String svg;
                try(InputStream in=connection.getInputStream()){svg=read(in);}
                height(svg);
                try(FileOutputStream out=new FileOutputStream(file)){out.write(svg.getBytes(StandardCharsets.UTF_8));}
                catch(IOException ignored){}
                return svg;
            }finally{connection.disconnect();}
        }catch(IOException unavailable){if(cached!=null)return cached;throw unavailable;}
    }
    private static String read(InputStream in)throws IOException {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] buffer=new byte[4096];int n;
        while((n=in.read(buffer))!=-1){if(out.size()+n>LIMIT)throw new IOException("Diagram too large");out.write(buffer,0,n);}
        return new String(out.toByteArray(),StandardCharsets.UTF_8);
    }
    static int height(String svg)throws IOException {
        if(!svg.trim().startsWith("<svg"))throw new IOException("Invalid diagram");
        Matcher match=Pattern.compile("viewBox=\"0 0 360 ([0-9]+)\"").matcher(svg);
        if(!match.find())throw new IOException("Invalid diagram dimensions");
        int h=Integer.parseInt(match.group(1));if(h<40||h>1500)throw new IOException("Invalid height");return h;
    }
    static String imageHtml(String svg) {
        String encoded=android.util.Base64.encodeToString(svg.getBytes(StandardCharsets.UTF_8),android.util.Base64.NO_WRAP);
        // Treat the remote SVG only as an image. JavaScript and network loads are disabled.
        return "<!doctype html><html><head><meta name='viewport' content='width=device-width, initial-scale=1'><style>html,body{margin:0;padding:0;background:transparent;}img{display:block;width:100%;height:auto;}</style></head><body><img alt='Theory diagram' src='data:image/svg+xml;base64,"+encoded+"'></body></html>";
    }
    private TheoryImages(){}
}
