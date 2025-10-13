package br.gov.capes.arq.jsf.filter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletResponseWrapper;

/**
 * 
 * @author Mário Melo
 *
 */
@WebFilter(urlPatterns="/*")
public class CharsetFilter implements Filter {

	private String encoding;

	public void init(FilterConfig config) throws ServletException {	
		this.encoding = "UTF-8";		
	}

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain next) throws IOException, ServletException {
		request.setCharacterEncoding(this.encoding);		
		response.setCharacterEncoding(this.encoding);

		HttpServletRequest req = (HttpServletRequest) request;

		if ("partial/ajax".equals(req.getHeader("Faces-Request"))) {
			response.setContentType("text/xml");
			response.setCharacterEncoding(encoding);
			//res.getWriter().printf(FACES_REDIRECT_XML, request.getContextPath() + getLoginUrl());
		}else{
			response.setCharacterEncoding(encoding);
		}
		  
		req.setCharacterEncoding(encoding);  

		// Create a wrapper around the response, so we can intercept it and change it later  
		//CharResponseWrapper wrapper = new CharResponseWrapper( (HttpServletResponse) response);  

		// Now let the request go through other filters and the servlet 
		next.doFilter(request, response);
		//next.doFilter(req, wrapper);  

//		PrintWriter respStream = response.getWriter();  
//
//		// if content type is text/html, set character encoding  
//		if(wrapper.getContentType().substring(0,9).equals("text/html") && !wrapper.getContentType().contains("UTF-8")) {  
//			((HttpServletResponse) response).setHeader("Content-Type", "text/html;charset=" + encoding);  
//			((HttpServletResponse) response).setHeader("X-Wrapper-Encoding", "text/html;charset=" + wrapper.getCharacterEncoding());  
//
//			// Now transfer the content from the wrapper to the response  
//			respStream.write(wrapper.toString());      
//
//		} else {  
//			// Not text/html, so we just want the plain character stream  
//			response.getOutputStream().write(wrapper.getByteArray().);
//		}  



	}

	public void destroy() {
	}


	private static class ByteArrayServletStream extends ServletOutputStream
	{
		ByteArrayOutputStream baos;

		ByteArrayServletStream(ByteArrayOutputStream baos)
		{
			this.baos = baos;
		}

		public void write(int param) throws IOException
		{
			baos.write(param);
		}
	}

	private static class ByteArrayPrintWriter
	{

		private ByteArrayOutputStream baos = new ByteArrayOutputStream();

		private PrintWriter pw = new PrintWriter(baos);

		private ServletOutputStream sos = new ByteArrayServletStream(baos);

		public PrintWriter getWriter()
		{
			return pw;
		}

		public ServletOutputStream getStream()
		{
			return sos;
		}

		byte[] toByteArray()
		{
			return baos.toByteArray();
		}
	}

	public class CharResponseWrapper extends HttpServletResponseWrapper
	{
		private ByteArrayPrintWriter output;
		private boolean usingWriter;

		public CharResponseWrapper(HttpServletResponse response)
		{
			super(response);
			usingWriter = false;
			output = new ByteArrayPrintWriter();
		}

		public byte[] getByteArray()
		{
			return output.toByteArray();
		}

		@Override
		public ServletOutputStream getOutputStream() throws IOException
		{
			// will error out, if in use
			if (usingWriter) {
				super.getOutputStream();
			}
			usingWriter = true;
			return output.getStream();
		}

		@Override
		public PrintWriter getWriter() throws IOException
		{
			// will error out, if in use
			if (usingWriter) {
				super.getWriter();
			}
			usingWriter = true;
			return output.getWriter();
		}

		public String toString()
		{
			return output.toString();
		}
	}

}
