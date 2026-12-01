package ies.puesto.peliculas.repository;

import ies.puesto.peliculas.entity.ActorEntity;

import java.nio.file.Files;
import java.nio.file.Path;

public class EjemploRepositoryJdbc {
    String jdbcUrl ="dat/test.db";
    //String jdbcUrl = "jdbc:sqlite:data/test.db";

    public EjemploRepositoryJdbc() {
        this("dat/test.db");
    }

    public EjemploRepositoryJdbc(String jdbc) {
        String url = jdbcUrl.replace("jdbc:sqlite:","");
        Path path = Path.of(url);
        if(Files.exists(path)) {
            throw new RuntimeException("El archivo no existe");
        }
    }

    public ActorEntity findById(String id){
        String sql = "ssssss";
        ActorEntity actorEntity = null;
        return actorEntity;
    }
}
