# LL-61: this Dockerfile works, but it isn't production-ready. Fix it.
FROM python:latest
WORKDIR /app
COPY . .
RUN pip install -r requirements.txt
ENV LIFFEY_SECRET=dev-secret-change-me
EXPOSE 8000
CMD ["uvicorn", "app.main:app"]
