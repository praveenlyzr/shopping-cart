package com.shashi.srv;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.shashi.service.impl.ProductServiceImpl;

@WebServlet("/ShowImage")
public class ShowImage extends HttpServlet {
	private static final long serialVersionUID = 1L;

	public ShowImage() {
		super();
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String prodId = request.getParameter("pid");

		ProductServiceImpl dao = new ProductServiceImpl();

		byte[] image = dao.getImage(prodId);

		if (image == null) {
			String imagesDirPath = request.getServletContext().getRealPath("images");
			File imagesDir = new File(imagesDirPath);
			File fallback = new File(imagesDir, "noimage.jpg");
			String canonicalImagesDir = imagesDir.getCanonicalPath();
			String canonicalFallback = fallback.getCanonicalPath();
			if (!canonicalFallback.startsWith(canonicalImagesDir + File.separator)) {
				response.sendError(HttpServletResponse.SC_FORBIDDEN);
				return;
			}
			BufferedImage originalImage = ImageIO.read(fallback);
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ImageIO.write(originalImage, "jpg", baos);
			image = baos.toByteArray();
		}

		ServletOutputStream sos = null;

		sos = response.getOutputStream();

		sos.write(image);

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		doGet(request, response);
	}

}
