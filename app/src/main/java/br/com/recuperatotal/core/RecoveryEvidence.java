package br.com.recuperatotal.core;

/** Proveniência e classificação de cada resultado. */
public final class RecoveryEvidence {
    public enum Status { FOUND_INTACT, CARVED, PARTIAL, RENAMED_SUGGESTION, SYNTHETIC_ESTIMATE, UNRECOVERABLE_OR_NOT_ACCESSIBLE }
    public final Status status;
    public final String method, sourceDescription, sha256, limitation;
    public final long sourceOffset;
    public final int confidencePercent;
    public RecoveryEvidence(Status status, String method, String sourceDescription, long sourceOffset, String sha256, int confidencePercent, String limitation) {
        if (status == null) throw new IllegalArgumentException("status obrigatório");
        if (confidencePercent < 0 || confidencePercent > 100) throw new IllegalArgumentException("confiança inválida");
        this.status=status; this.method=method==null?"":method; this.sourceDescription=sourceDescription==null?"":sourceDescription;
        this.sourceOffset=sourceOffset; this.sha256=sha256==null?"":sha256; this.confidencePercent=confidencePercent; this.limitation=limitation==null?"":limitation;
    }
    public boolean isSynthetic() { return status == Status.SYNTHETIC_ESTIMATE; }
}
