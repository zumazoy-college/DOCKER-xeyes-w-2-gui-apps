FROM debian:bookworm-slim

RUN apt-get update && \
    apt-get install -y gedit && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

CMD ["gedit"]
