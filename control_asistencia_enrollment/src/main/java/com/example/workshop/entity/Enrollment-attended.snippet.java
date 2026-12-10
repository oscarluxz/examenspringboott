// Agregar dentro de la entidad Enrollment.
// Inicializa en false tanto en Java como en la base de datos.

@Column(nullable = false)
private Boolean attended = false;

// Si tu entidad usa Lombok @Getter/@Setter, no necesitas getters/setters manuales.
// Si no usa Lombok, agrega:
// public Boolean getAttended() { return attended; }
// public void setAttended(Boolean attended) { this.attended = attended; }
