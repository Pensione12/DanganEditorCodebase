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
        return null;
    }
}