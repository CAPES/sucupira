package br.gov.capes.arq.jsf.context;

import java.io.IOException;

import javax.faces.context.PartialResponseWriter;
import javax.faces.context.ResponseWriter;

/**
 * 
 * @author Mário Melo
 *
 */

public class EncodingPartialResponseWriter extends PartialResponseWriter{

	public EncodingPartialResponseWriter(ResponseWriter writer) {
		super(writer);
	}

	@Override
	public void startDocument() throws IOException {
		ResponseWriter writer = getWrapped();
		writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		writer.startElement("partial-response", null);
	}
}
