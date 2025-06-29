#ifndef IDATA_H
#define IDATA_H

#include <string>
using namespace std;

class IData {
public:

    // Save/load the Bloom filter bit array
    virtual void saveBitArray(const int* bitArray, int size) const = 0;
    virtual void loadBitArray(int* bitArray, int size) const = 0;

    // Add/check blacklisted URLs
    virtual void addUrl(const string& url) = 0;
    virtual bool urlExists(const string& url) const = 0;
    virtual void deleteUrl(const string& url) =0;

    virtual ~IData() = default;
};

#endif // IDATA_H
