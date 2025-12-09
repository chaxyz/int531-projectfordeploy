package dev.ssi.two.backend.entities.internal;

import lombok.Data;

import java.io.Serializable;

@Data
public class BoardAccessId implements Serializable {
    private String oid;
    private String boardId;

    public BoardAccessId() {
    }

    public BoardAccessId(String oid, String boardId) {
        this.oid = oid;
        this.boardId = boardId;
    }
}
