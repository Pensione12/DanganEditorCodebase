package org.example.Map.Loader;

import org.example.Map.Loader.Data.TiledTileSetInfo;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;

import java.io.File;

/**
 * Loads tileset information from a TSX which is XML type file exported from Tiled
 * Uses JSoup to parse XML and extract tile size and image path
 */
public class TileSetLoader {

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
            System.out.println("Im getting" + tsxfile.getPath());
            System.out.println("Loading TSX: " + tsxfile);

            Document doc = Jsoup.parse(tsxfile, "UTF-8", "", Parser.xmlParser());

            Element tileset = doc.selectFirst("tileset");
            Element image = doc.selectFirst("image");

            TiledTileSetInfo info = new TiledTileSetInfo();
            info.firstGID = firstGID;
            info.tileHeight = Integer.parseInt(tileset.attr("tileheight"));
            info.tileWidth = Integer.parseInt(tileset.attr("tilewidth"));

            String png = image.attr("source");

            File pngfile = new File(tsxfile.getParentFile(), png);
            info.imagePath = pngfile.getAbsolutePath();

            System.out.println("PNG relative: " + png);
            System.out.println("PNG resolved: " + pngfile.getAbsolutePath());


            return info;

        } catch (Exception e) {
            throw new RuntimeException("not loaded tilset" + tsxPath + e);
        }
    }
}