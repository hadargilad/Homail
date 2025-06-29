# Stage 1: Build everything
FROM ubuntu:22.04 AS builder

ENV DEBIAN_FRONTEND=noninteractive

# Install necessary packages
RUN apt-get update && apt-get install -y \
    cmake \
    g++ \
    make \
    git \
    libgtest-dev

# Build GoogleTest
RUN cd /usr/src/gtest && cmake . && make && cp lib/*.a /usr/lib

# Set working directory for build
WORKDIR /app

# Copy all project files
COPY . .

# Build test executable
RUN g++ -std=c++17 \
    tests/test_*.cpp \
    BloomFilter.cpp \
    BloomFilterApp.cpp \
    FileData.cpp \
    StdHash.cpp \
    PostCommand.cpp \
    GetCommand.cpp \
    DeleteCommand.cpp \
    -Iheadersfiles \
    -lgtest -lgtest_main -pthread \
    -o /app/tests_runner

# Build the server 
RUN g++ -std=c++17 \
    server/server.cpp \
    BloomFilter.cpp \
    BloomFilterApp.cpp \
    FileData.cpp \
    StdHash.cpp \
    PostCommand.cpp \
    GetCommand.cpp \
    DeleteCommand.cpp \
    -Iheadersfiles \
    -o /app/bloom_server

# Stage 2: Runtime image
FROM ubuntu:22.04

WORKDIR /app

# Install runtime dependencies
RUN apt-get update && apt-get install -y libstdc++6

# Copy built binaries from builder stage
COPY --from=builder /app/tests_runner /app/tests_runner
COPY --from=builder /app/bloom_server /app/bloom_server

# Optional: create data directory
RUN mkdir -p /app/data

# Default command
CMD ["sh", "-c", "echo 'Run with: ./bloom_server <args> or ./tests_runner'"]
