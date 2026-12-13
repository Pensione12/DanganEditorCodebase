package org.example.Editor.Project;

import com.google.gson.JsonElement;

import java.io.IOException;
import java.util.List;

/** Read and write whole JSON or Tiled documents, including fields the game loaders ignore. */
public interface ProjectRepository {
    List<ProjectFile> files() throws IOException;
    JsonElement read(ProjectFile file) throws IOException;
    void write(ProjectFile file, JsonElement content) throws IOException;
}
