package dev.everworld;

import java.io.Writer;
import java.util.ArrayList;
import java.util.List;

/** Emit the same schema 4 strings without a second world-sized JSON buffer. */
final class SavePages extends Writer {
    static final int SIZE=12_000;
    private final char[] buffer=new char[SIZE];
    private final List<String> pages=new ArrayList<>();
    private int used;

    @Override public void write(int ch) {
        buffer[used++]=(char)ch;
        if (used==SIZE) flush();
    }

    @Override public void write(String value,int off,int len) {
        while (len>0) {
            int n=Math.min(len,SIZE-used);
            value.getChars(off,off+n,buffer,used);
            used+=n;
            off+=n;
            len-=n;
            if (used==SIZE) flush();
        }
    }

    @Override public void write(char[] value,int off,int len) {
        while (len>0) {
            int n=Math.min(len,SIZE-used);
            System.arraycopy(value,off,buffer,used,n);
            used+=n;
            off+=n;
            len-=n;
            if (used==SIZE) flush();
        }
    }

    @Override public void flush() {
        if (used>0) pages.add(new String(buffer,0,used));
        used=0;
    }

    @Override public void close() { flush(); }

    List<String> finish() {
        flush();
        return pages;
    }
}
