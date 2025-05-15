package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto;

public class MinimalEventInfoDto {
    Long id;
    String name;
    String stageName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStageName() {
        return stageName;
    }

    public void setStageName(String stageName) {
        this.stageName = stageName;
    }


    @Override
    public String toString() {
        return "id: " + id + ", name: " + name;
    }
}
