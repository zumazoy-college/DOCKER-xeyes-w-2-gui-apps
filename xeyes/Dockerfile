FROM debian:bookworm-slim

RUN apt-get update && \
    apt-get install -y x11-apps && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

CMD ["xeyes"]
