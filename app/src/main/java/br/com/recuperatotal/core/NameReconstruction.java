package br.com.recuperatotal.core;
import java.util.ArrayList;import java.util.Collections;import java.util.List;

/** Sugere nomes; não afirma que o nome reconstruído é original sem evidência. */
public final class NameReconstruction {
    public static final class Evidence { public final String candidateName,source; public final int weight; public Evidence(String n,String s,int w){if(w<0||w>100)throw new IllegalArgumentException("peso inválido");candidateName=n;source=s;weight=w;} }
    public static final class Suggestion { public final String name; public final int confidence; public final List<String> sources; Suggestion(String n,int c,List<String>s){name=n;confidence=c;sources=Collections.unmodifiableList(s);} }
    public Suggestion suggest(String fallback,List<Evidence> evidence){
        if(evidence==null||evidence.isEmpty())return new Suggestion(fallback==null?"recuperado_sem_nome":fallback,0,Collections.<String>emptyList());
        Evidence best=null;for(Evidence e:evidence)if(e!=null&&e.candidateName!=null&&!e.candidateName.trim().isEmpty()&&(best==null||e.weight>best.weight))best=e;
        if(best==null)return new Suggestion(fallback==null?"recuperado_sem_nome":fallback,0,Collections.<String>emptyList());
        List<String> src=new ArrayList<>();for(Evidence e:evidence)if(e!=null&&best.candidateName.equals(e.candidateName)&&e.source!=null)src.add(e.source);
        return new Suggestion(best.candidateName,best.weight,src);
    }
}
