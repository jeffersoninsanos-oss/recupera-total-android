package br.com.recuperatotal.core;

import java.util.Locale;

/**
 * Identificação por assinaturas binárias conhecidas.
 * A extensão recomendada indica o formato detectado; não prova qual extensão histórica o usuário usava.
 */
public final class SignatureCatalog {
    public static final class Detection {
        public final String format, recommendedExtension, currentExtension;
        public final boolean extensionMatches;
        Detection(String f,String e,String c,boolean m){format=f;recommendedExtension=e;currentExtension=c;extensionMatches=m;}
    }
    private SignatureCatalog() {}

    public static Detection detect(byte[] b,String filename) {
        if(b==null)b=new byte[0];
        String f="UNKNOWN",e="";
        if(starts(b,255,216,255)){f="JPEG";e="jpg";}
        else if(starts(b,137,80,78,71,13,10,26,10)){f="PNG";e="png";}
        else if(startsAscii(b,"GIF87a")||startsAscii(b,"GIF89a")){f="GIF";e="gif";}
        else if(b.length>=12&&asciiAt(b,0,"RIFF")&&asciiAt(b,8,"WEBP")){f="WEBP";e="webp";}
        else if(b.length>=12&&asciiAt(b,0,"RIFF")&&asciiAt(b,8,"WAVE")){f="WAV";e="wav";}
        else if(b.length>=12&&asciiAt(b,0,"RIFF")&&asciiAt(b,8,"AVI ")){f="AVI";e="avi";}
        else if(startsAscii(b,"OggS")&&isOggOpus(b)){f="OPUS";e="opus";}
        else if(startsAscii(b,"OggS")){f="OGG";e="ogg";}
        else if(startsAscii(b,"fLaC")){f="FLAC";e="flac";}
        else if(startsAscii(b,"ID3")||starts(b,255,251)||starts(b,255,243)||starts(b,255,250)){f="MP3";e="mp3";}
        else if(isAdts(b)){f="AAC";e="aac";}
        else if(startsAscii(b,"#!AMR")){f="AMR";e="amr";}
        else if(startsAscii(b,"MThd")){f="MIDI";e="mid";}
        else if(b.length>=4&&asciiAt(b,0,"ftyp")){f=isoType(b);e=isoExtension(f);}
        else if(startsAscii(b,"%PDF-")){f="PDF";e="pdf";}
        else if(starts(b,80,75,3,4)||starts(b,80,75,5,6)||starts(b,80,75,7,8)){f="ZIP";e="zip";}
        else if(startsAscii(b,"Rar!\u001a\u0007")){f="RAR";e="rar";}
        else if(starts(b,55,122,188,175,39,28)){f="7-Zip";e="7z";}
        else if(starts(b,31,139)){f="GZIP";e="gz";}
        else if(starts(b,66,90,104)){f="BZIP2";e="bz2";}
        else if(starts(b,253,55,122,88,90,0)){f="XZ";e="xz";}
        else if(startsAscii(b,"SQLite format 3")){f="SQLite";e="db";}
        else if(startsAscii(b,"BM")){f="BMP";e="bmp";}
        else if(startsAscii(b,"II*\u0000")||startsAscii(b,"MM\u0000*")){f="TIFF";e="tif";}
        else if(startsAscii(b,"8BPS")){f="Photoshop";e="psd";}
        else if(startsAscii(b,"{\\rtf")){f="RTF";e="rtf";}
        else if(starts(b,208,207,17,224,161,177,26,225)){f="OLE Compound";e="ole";}
        else if(startsAscii(b,"MZ")){f="Windows executable";e="exe";}
        else if(starts(b,127,69,76,70)){f="ELF";e="elf";}
        else if(b.length>=262&&asciiAt(b,257,"ustar")){f="TAR";e="tar";}

        String c=extension(filename);
        boolean match=e.length()>0&&(c.equals(e)||aliases(f,c));
        return new Detection(f,e,c,match);
    }
    private static boolean aliases(String f,String c) {
        if(f.equals("JPEG"))return c.equals("jpeg")||c.equals("jpe");
        if(f.equals("ISO-BMFF/MP4"))return c.equals("m4v")||c.equals("mov")||c.equals("3gp")||c.equals("heic")||c.equals("heif");
        if(f.equals("ZIP"))return c.equals("apk")||c.equals("docx")||c.equals("xlsx")||c.equals("pptx")||c.equals("odt")||c.equals("ods")||c.equals("odp")||c.equals("epub");
        if(f.equals("TIFF"))return c.equals("tiff");
        if(f.equals("MIDI"))return c.equals("midi");
        return false;
    }
    private static boolean isAdts(byte[] b){return b.length>=2&&(b[0]&255)==255&&((b[1]&246)==240);}
    private static String isoType(byte[] b){
        String brand=b.length>=12?new String(b,8,4):"";
        if(brand.startsWith("3g"))return "3GP";
        if(brand.equals("qt  "))return "QuickTime";
        if(brand.startsWith("hei")||brand.startsWith("mif"))return "HEIF/HEIC";
        return "ISO-BMFF/MP4";
    }
    private static String isoExtension(String f){if(f.equals("3GP"))return "3gp";if(f.equals("QuickTime"))return "mov";if(f.equals("HEIF/HEIC"))return "heic";return "mp4";}
    private static boolean isOggOpus(byte[] b){
        if(b.length<27)return false;
        int segments=b[26]&255;
        if(b.length<27+segments)return false;
        int start=27+segments,packet=0;
        for(int i=0;i<segments;i++){int len=b[27+i]&255;packet+=len;if(len<255)break;}
        return packet>=8&&start+8<=b.length&&asciiAt(b,start,"OpusHead");
    }
    private static String extension(String n){if(n==null)return "";int p=n.lastIndexOf('.');return p<0?"":n.substring(p+1).toLowerCase(Locale.ROOT);}
    private static boolean starts(byte[] b,int...v){if(b.length<v.length)return false;for(int i=0;i<v.length;i++)if((b[i]&255)!=v[i])return false;return true;}
    private static boolean startsAscii(byte[] b,String s){return asciiAt(b,0,s);}
    private static boolean asciiAt(byte[] b,int p,String s){if(p<0||b.length<p+s.length())return false;for(int i=0;i<s.length();i++)if(b[p+i]!=(byte)s.charAt(i))return false;return true;}
}
