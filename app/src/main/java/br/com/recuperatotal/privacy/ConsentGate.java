package br.com.recuperatotal.privacy;

/** Portão explícito para capacidades privilegiadas futuras. */
public final class ConsentGate {
    private ConsentGate() {}
    public static final String ROOT_ACCESS="ROOT_ACCESS", RAW_STORAGE_IMAGE="RAW_STORAGE_IMAGE", APP_EXPORTED_BACKUP="APP_EXPORTED_BACKUP";
    /** Nada é autorizado por padrão; aprovação deve ser específica e dada pelo usuário. */
    public static boolean isAuthorized(String capability,boolean explicitUserApproval){return capability!=null&&!capability.trim().isEmpty()&&explicitUserApproval;}
}
