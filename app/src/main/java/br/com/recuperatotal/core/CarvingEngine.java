package br.com.recuperatotal.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Carving inicial de JPEG, PNG e PDF em uma imagem/arquivo fornecido pelo usuário.
 * Não lê setores físicos do aparelho: a origem precisa ser um fluxo que o usuário autorizou.
 */
public final class CarvingEngine {
    public interface Listener {
        void onCandidate(Candidate candidate) throws IOException;
    }
    public static final class Candidate {
        public final String format, extension;
        public final long offset;
        public final byte[] bytes;
        Candidate(String f,String e,long o,byte[] b){format=f;extension=e;offset=o;bytes=b;}
    }
    public static final class Summary {
        public final long bytesScanned;
        public final int candidates;
        public final boolean scanLimitReached;
        Summary(long b,int c,boolean l){bytesScanned=b;candidates=c;scanLimitReached=l;}
    }
    private static final int MAX_CANDIDATE_DEFAULT=32*1024*1024;
    private CarvingEngine() {}

    public static Summary scan(InputStream input,long maxScanBytes,int maxCandidates,
                               int maxCandidateBytes,Listener listener)throws IOException {
        if(input==null||listener==null)throw new IllegalArgumentException("entrada e listener obrigatórios");
        if(maxScanBytes<1||maxCandidates<1||maxCandidateBytes<16)throw new IllegalArgumentException("limites inválidos");
        final byte[] win=new byte[8]; int winCount=0, candidates=0;
        ByteArrayOutputStream current=null; String format=null,extension=null; long start=-1, scanned=0;
        int t1=-1,t2=-1,t3=-1,t4=-1,t5=-1,t6=-1,t7=-1,t8=-1;
        while(scanned<maxScanBytes && candidates<maxCandidates) {
            int value=input.read(); if(value<0)break; scanned++;
            if(current!=null) {
                current.write(value);
                 t8=t7;t7=t6;t6=t5;t5=t4;t4=t3;t3=t2;t2=t1;t1=value;
                int size=current.size();
                boolean done=false;
                if("JPEG".equals(format) && t2==255 && t1==217) done=true;
                else if("PNG".equals(format) && t8==73 && t7==69 && t6==78 && t5==68 && t4==174 && t3==66 && t2==96 && t1==130) done=true;
                else if("PDF".equals(format) && t5=='%' && t4=='%' && t3=='E' && t2=='O' && t1=='F') done=true;
                if(done) {
                    listener.onCandidate(new Candidate(format,extension,start,current.toByteArray()));
                    candidates++; current=null; format=null; extension=null; start=-1; winCount=0;
                } else if(size>=maxCandidateBytes) {
                    // Candidato truncado é descartado, nunca apresentado como arquivo íntegro.
                    current=null; format=null; extension=null; start=-1; winCount=0;
                }
                continue;
            }
            if(winCount<8)win[winCount++]=(byte)value;
            else {System.arraycopy(win,1,win,0,7);win[7]=(byte)value;}
            if(winCount>=3 && u(win[winCount-3])==255 && u(win[winCount-2])==216 && u(win[winCount-1])==255) {
                current=new ByteArrayOutputStream(); current.write(win,winCount-3,3);
                format="JPEG";extension="jpg";start=scanned-3;t1=255;t2=216;t3=255;t4=t5=t6=t7=t8=-1;
            } else if(winCount>=8 && startsPng(win)) {
                current=new ByteArrayOutputStream();current.write(win,0,8);
                format="PNG";extension="png";start=scanned-8;t1=130;t2=96;t3=66;t4=174;t5=10;t6=10;t7=80;t8=137;
            } else if(winCount>=5 && win[winCount-5]=='%' && win[winCount-4]=='P' && win[winCount-3]=='D' && win[winCount-2]=='F' && win[winCount-1]=='-') {
                current=new ByteArrayOutputStream();current.write(new byte[]{'%', 'P','D','F','-'});
                format="PDF";extension="pdf";start=scanned-5;t1='-';t2='F';t3='D';t4='P';t5='%';t6=t7=t8=-1;
            }
            
        }
        return new Summary(scanned,candidates,scanned>=maxScanBytes);
    }
    public static Summary scan(InputStream input,long maxScanBytes,int maxCandidates,Listener listener)throws IOException {
        return scan(input,maxScanBytes,maxCandidates,MAX_CANDIDATE_DEFAULT,listener);
    }
    private static int u(byte b){return b&255;}
    private static boolean startsPng(byte[] b){int[] s={137,80,78,71,13,10,26,10};for(int i=0;i<8;i++)if(u(b[i])!=s[i])return false;return true;}
    private static boolean ends(byte[] b,int[] s){if(b.length<s.length)return false;for(int i=0;i<s.length;i++)if(u(b[b.length-s.length+i])!=s[i])return false;return true;}
    private static boolean endsAscii(byte[] b,String s){if(b.length<s.length())return false;for(int i=0;i<s.length();i++)if(b[b.length-s.length()+i]!=(byte)s.charAt(i))return false;return true;}
}
