package org.example.Map.Loader;

import org.example.Map.Loader.Data.TiledTileSetInfo;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Loads tileset information from a TSX which is XML type file exported from Tiled
 * Uses JSoup to parse XML and extract tile size and image path
 */
public class TileSetLoader {
    private static final Logger LOG = LoggerFactory.getLogger(TileSetLoader.class);
    /**
     * Loads tileset data from a TSX file
     *
     * @param tsxPath path to the TSX file
     * @param firstGID first global tile ID assigned to this tileset
     * @return tileset data
     */
    public static TiledTileSetInfo load(String tsxPath, int firstGID) {
        try {
            File tsxfile = new File(tsxPath);

            LOG.info("INFO: Loading TSX path: {}", tsxfile.getPath());

            Document doc = Jsoup.parse(tsxfile, "UTF-8", "", Parser.xmlParser());

            Element tileset = doc.selectFirst("tileset");
            Element image = doc.selectFirst("image");

            TiledTileSetInfo info = new TiledTileSetInfo();
            info.firstGID = firstGID;

            if(tileset != null) {
                info.tileHeight = Integer.parseInt(tileset.attr("tileheight"));
                info.tileWidth = Integer.parseInt(tileset.attr("tilewidth"));
            } else {
                LOG.error("ERROR: Tileset is null, there will be errors");
            }

            String png = "";

            if(image != null) {
                png = image.attr("source");
            } else {
                LOG.error("ERROR: Image is null, leaving");
            }

            File pngfile = new File(tsxfile.getParentFile(), png);
            info.imagePath = pngfile.getAbsolutePath();

            LOG.info("INFO: PNG resolved for tileset{}", png);
            return info;

        } catch (Exception e) {
            LOG.error("ERROR: TilesetLoader exception: {}", String.valueOf(e));
            return null;
        }
    }
}