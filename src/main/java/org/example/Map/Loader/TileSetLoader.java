package org.example.Map.Loader;

import org.example.Map.Loader.Data.TiledTileSetInfo;
import org.jsoup.Jsoup;
import org.jsoup.parser.Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.net.URL;

public class TileSetLoader {
    private static final Logger LOG = LoggerFactory.getLogger(TileSetLoader.class);

    public static TiledTileSetInfo load(URL source, int firstGID) {
        if (source == null) return null;
        try (var stream = source.openStream()) {
            var doc = Jsoup.parse(stream, "UTF-8", source.toExternalForm(), Parser.xmlParser());
            var tileset = doc.selectFirst("tileset");
            var image = doc.selectFirst("image");
            if (tileset == null || image == null) return null;

            var info = new TiledTileSetInfo();
            info.firstGID = firstGID;
            info.tileHeight = Integer.parseInt(tileset.attr("tileheight"));
            info.tileWidth = Integer.parseInt(tileset.attr("tilewidth"));
            info.imagePath = new URL(source, image.attr("source").replace('\\', '/')).toExternalForm();
            return info;
        } catch (FileNotFoundException exception) {
            return null; // Some older maps use the shared Tilesets directory.
        } catch (Exception exception) {
            LOG.warn("Cannot load tileset {}", source, exception);
            return null;
        }
    }
}
