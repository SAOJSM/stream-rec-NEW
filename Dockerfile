FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

COPY . .

# Build using the repository's Gradle wrapper to keep versions consistent
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew && ./gradlew :stream-rec:build -x test --no-daemon

FROM debian:stable-slim
WORKDIR /app

# Build arguments for reproducible installs (override as needed)
ARG STREAMLINK_VERSION=latest
ARG TTVLOL_PLUGIN_URL=https://github.com/2bc4/streamlink-ttvlol/releases/latest/download/twitch.py

# Set timezone (can be overridden at runtime)
ENV TZ=Asia/Taipei
ENV LANG=C.UTF-8

RUN apt-get update -y && \
    apt-get install -y --no-install-recommends \
        python3 \
        python3-pip \
        python3-venv \
        tzdata \
        curl \
        ca-certificates \
        openjdk-21-jre-headless \
        ffmpeg && \
    # Create virtual environment for Python packages
    python3 -m venv /opt/venv && \
    if [ "$STREAMLINK_VERSION" = "latest" ]; then \
        /opt/venv/bin/pip install --no-cache-dir streamlink; \
    else \
        /opt/venv/bin/pip install --no-cache-dir "streamlink==${STREAMLINK_VERSION}"; \
    fi && \
    # Install streamlink twitch plugin
    mkdir -p /root/.local/share/streamlink/plugins && \
    curl -fSL -o /root/.local/share/streamlink/plugins/twitch.py "$TTVLOL_PLUGIN_URL" && \
    # Clean up to reduce image size
    apt-get clean && \
    rm -rf /tmp/* /var/lib/apt/lists/* /var/tmp/* /var/log/* /usr/share/man /usr/share/doc

# Activate virtual environment
ENV PATH="/opt/venv/bin:$PATH"

# Copy jar from builder
COPY --from=builder /app/stream-rec/build/libs/stream-rec.jar app.jar

EXPOSE 12555

CMD ["java", "-jar", "app.jar"]
