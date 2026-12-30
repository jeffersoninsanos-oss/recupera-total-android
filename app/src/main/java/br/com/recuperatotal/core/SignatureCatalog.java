package br.com.recuperatotal.core;
import java.util.Locale;

/** Identificação preliminar por assinatura binária; exige validação estrutural posterior. */
public final class SignatureCatalog {
    public static final class Detection {
        public final String format, recommendedExtension;
        public final boolean extensionMatches;
        Detection(String f,String e,boolean m){format=f;recommendedExtension=e;extensionMatches=m;}
    }
    private SignatureCatalog() {}
    public static Detection detect(byte[] b,String filename) {
        if(b==null)b=new byte[0]; String f="UNKNOWN",e="";
        if(starts(b,255,216,255)){f="JPEG";e="jpg";}
        else if(starts(b,137,80,78,71,13,10,26,10)){f="PNG";e="png";}
        else if(startsAscii(b,"GIF87a")||startsAscii(b,"GIF89a")){f="GIF";e="gif";}
        else if(b.length>=12&&asciiAt(b,0,"RIFF")&&asciiAt(b,8,"WEBP")){f="WEBP";e="webp";}
        else if(b.length>=8&&asciiAt(b,4,"ftyp")){f="ISO-BMFF/MP4";e="mp4";}
        else if(startsAscii(b,"%PDF-")){f="PDF";e="pdf";}
        else if(starts(b,80,75,3,4)||starts(b,80,75,5,6)||starts(b,80,75,7,8)){f="ZIP/OOXML";e="zip";}
        else if(startsAscii(b,"ID3")||starts(b,255,251)||starts(b,255,243)){f="MP3";e="mp3";}
        else if(startsAscii(b,"OggS")&&isOggOpus(b)){f="OPUS";e="opus";}\n        else if(startsAscii(b,"OggS")){f="OGG";e="ogg";}
        else if(startsAscii(b,"SQLite format 3")){f="SQLite";e="db";}
        else if(startsAscii(b,"Rar!\u001a\u0007")){f="RAR";e="rar";}
        else if(starts(b,55,122,188,175,39,28)){f="7-Zip";e="7z";}
        else if(startsAscii(b,"BM")){f="BMP";e="bmp";}
        else if(startsAscii(b,"II*\u0000")||startsAscii(b,"MM\u0000*")){f="TIFF";e="tif";}
        String a=extension(filename); boolean ok=e.length()>0&&(a.equals(e)||(f.equals("JPEG")&&a.equals("jpeg"))||(f.equals("ISO-BMFF/MP4")&&(a.equals("m4v")||a.equals("mov")))||(f.equals("ZIP/OOXML")&&(a.equals("docx")||a.equals("xlsx")||a.equals("pptx")||a.equals("odt")||a.equals("ods"))));
        return new Detection(f,e,ok);
    }
    private static boolean isOggOpus(byte[] b){if(b.length<27)return false;int segments=b[26]&255;if(b.length<27+segments)return false;int start=27+segments,packet=0;for(int i=0;i<segments;i++){int len=b[27+i]&255;packet+=len;if(len<255)break;}return packet>=8&&start+8<=b.length&&asciiAt(b,start,"OpusHead");}\n    private static String extension(String n){if(n==null)return "";int p=n.lastIndexOf('.');return p<0?"":n.substring(p+1).toLowerCase(Locale.ROOT);}
    private static boolean starts(byte[] b,int...v){if(b.length<v.length)return false;for(int i=0;i<v.length;i++)if((b[i]&255)!=v[i])return false;return true;}
    private static boolean startsAscii(byte[] b,String s){if(b.length<s.length())return false;for(int i=0;i<s.length();i++)if(b[i]!=(byte)s.charAt(i))return false;return true;}
    private static boolean asciiAt(byte[] b,int p,String s){if(b.length<p+s.length())return false;for(int i=0;i<s.length();i++)if(b[p+i]!=(byte)s.charAt(i))return false;return true;}
}
