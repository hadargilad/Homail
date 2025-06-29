#ifndef DELETECOMMAND_H
#define DELETECOMMAND_H

#include "ICommand.h"
#include "BloomFilter.h"

class DeleteCommand : public ICommand {
private:
    BloomFilter* m_filter;

public:
    DeleteCommand(BloomFilter* filter)
        : m_filter(filter) {}

    string execute(const std::string& url) override;
};

#endif // DELETECOMMAND_H
